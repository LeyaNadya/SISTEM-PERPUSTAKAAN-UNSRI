package config;

/** Kegagalan akses data (SQL atau koneksi) yang dibungkus menjadi pengecualian tak terperiksa. */
public class DataException extends RuntimeException {
    public DataException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
