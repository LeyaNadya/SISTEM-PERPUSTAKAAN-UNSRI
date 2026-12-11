package model;

/** Penolakan karena aturan bisnis. Pesannya ditampilkan langsung kepada pengguna. */
public class AturanException extends RuntimeException {
    public AturanException(String pesan) {
        super(pesan);
    }
}
