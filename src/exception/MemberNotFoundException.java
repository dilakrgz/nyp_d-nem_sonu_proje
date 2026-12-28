package exception;


 //Verilen üye numarası ile kayıtlı bir üye bulunamadığında fırlatılır.
public class MemberNotFoundException extends Exception {

    /**
     * @param memberId bulunamayan üyenin numarası
     */
    public MemberNotFoundException(int memberId) {
        super("Üye bulunamadı! Üye No: " + memberId);
    }
}
