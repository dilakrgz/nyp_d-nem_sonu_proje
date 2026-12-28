package exception;


// Ödünç verilmek istenen kitap müsait değilse fırlatılır
// Exception sınıfından türediği için checked bir istisnadır yani bu istisnayı
// fırlatabilecek metotlar "throws" ile bildirmek, çağıranlar ise yakalamak zorundadır.

public class BookNotAvailableException extends Exception {

    /**
     * @param message kullanıcıya gösterilecek hata mesajı
     */
    public BookNotAvailableException(String message) {
        super(message);
    }
}
