package vault;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Защищённое хранилище паролей.
 * Формат файла: [соль 16 байт][IV 12 байт][шифртекст AES-GCM].
 * Ключ AES выводится из мастер-пароля через PBKDF2WithHmacSHA256 с солью.
 */
public final class PasswordVault {

    public record Entry(String site, String login, String password) {}

    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RND = new SecureRandom();

    private final Path file;
    private final byte[] salt;
    private final SecretKeySpec key;
    private final Map<String, Entry> entries = new TreeMap<>();

    private PasswordVault(Path file, byte[] salt, SecretKeySpec key) {
        this.file = file;
        this.salt = salt;
        this.key = key;
    }

    public static PasswordVault open(Path file, char[] master)
            throws GeneralSecurityException, IOException {
        if (!Files.exists(file)) {
            byte[] salt = new byte[SALT_LEN];
            RND.nextBytes(salt);
            return new PasswordVault(file, salt, deriveKey(master, salt));
        }

        byte[] all = Files.readAllBytes(file);
        if (all.length < SALT_LEN + IV_LEN + TAG_BITS / 8) {
            throw new IOException("Файл хранилища повреждён");
        }

        byte[] salt = Arrays.copyOfRange(all, 0, SALT_LEN);
        byte[] iv = Arrays.copyOfRange(all, SALT_LEN, SALT_LEN + IV_LEN);
        byte[] body = Arrays.copyOfRange(all, SALT_LEN + IV_LEN, all.length);
        SecretKeySpec key = deriveKey(master, salt);

        byte[] plain;
        try {
            plain = aesGcm(Cipher.DECRYPT_MODE, key, iv, body);
        } catch (AEADBadTagException e) {
            throw new SecurityException("Неверный мастер-пароль или файл повреждён");
        }

        PasswordVault vault = new PasswordVault(file, salt, key);
        for (String line : new String(plain, StandardCharsets.UTF_8).split("\n")) {
            String[] p = line.split("\t", 3);
            if (p.length == 3) {
                vault.entries.put(p[0], new Entry(p[0], p[1], p[2]));
            }
        }
        return vault;
    }

    public void put(String site, String login, String password) {
        for (String field : new String[]{site, login, password}) {
            if (field == null || field.isEmpty() || field.contains("\t") || field.contains("\n")) {
                throw new IllegalArgumentException(
                        "Поля не могут быть пустыми и содержать табуляцию или перевод строки");
            }
        }
        entries.put(site, new Entry(site, login, password));
    }

    public Optional<Entry> get(String site) {
        return Optional.ofNullable(entries.get(site));
    }

    public boolean remove(String site) {
        return entries.remove(site) != null;
    }

    public List<Entry> all() {
        return List.copyOf(entries.values());
    }

    public void save() throws GeneralSecurityException, IOException {
        StringBuilder sb = new StringBuilder();
        for (Entry e : entries.values()) {
            sb.append(e.site()).append('\t')
              .append(e.login()).append('\t')
              .append(e.password()).append('\n');
        }
        byte[] iv = new byte[IV_LEN];
        RND.nextBytes(iv);
        byte[] body = aesGcm(Cipher.ENCRYPT_MODE, key, iv,
                sb.toString().getBytes(StandardCharsets.UTF_8));

        byte[] out = ByteBuffer.allocate(SALT_LEN + IV_LEN + body.length)
                .put(salt).put(iv).put(body).array();
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, out);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private static SecretKeySpec deriveKey(char[] master, byte[] salt)
            throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(master, salt, ITERATIONS, KEY_BITS);
        try {
            byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return new SecretKeySpec(raw, "AES");
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] aesGcm(int mode, SecretKeySpec key, byte[] iv, byte[] data)
            throws GeneralSecurityException {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(mode, key, new GCMParameterSpec(TAG_BITS, iv));
        return c.doFinal(data);
    }
}
