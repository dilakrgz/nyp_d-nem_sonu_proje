package exception;

/**
 * Setter metotlarında null, boş ya da aralık dışı bir değer verildiğinde fırlatılır.
 * RuntimeException sınıfından türediği için unchecked istisnadır derleyici yakalanmasını zorunlu tutmaz
 */
public class InvalidValueException extends RuntimeException {

    /**
     * @param message hatanın nedenini açıklayan mesaj
     */
    public InvalidValueException(String message) {
        super(message);
    }
}
