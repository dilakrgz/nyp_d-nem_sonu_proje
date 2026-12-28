package exception;


//Verilen ID ile katalogda kitap bulunamadığında ya da kitaba ait aktif ödünç kaydı olmadığında fırlatılır

public class BookNotFoundException extends Exception {

    /**
     * @param message kullanıcıya gösterilecek hata mesajı
     */
    public BookNotFoundException(String message) {
        super(message);
    }
}
