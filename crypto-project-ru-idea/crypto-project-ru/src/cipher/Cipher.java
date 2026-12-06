package cipher;

/** Общий интерфейс для всех шифров. */
public interface Cipher {
    String name();
    String encrypt(String text, String key);
    String decrypt(String text, String key);
}
