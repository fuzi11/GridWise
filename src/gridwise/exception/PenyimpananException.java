package gridwise.exception;

public class PenyimpananException extends Exception {
    public PenyimpananException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}