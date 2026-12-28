package exception;

//Bir üye kendisine tanınan en fazla ödünç kitap sınırına ulaştığında yeni kitap almaya çalışırsa fırlatılır

public class LoanLimitExceededException extends RuntimeException {

    /**
     * @param memberName sınırı aşan üyenin adı
     * @param limit      üyenin ödünç alabileceği en fazla kitap sayısı
     */
    public LoanLimitExceededException(String memberName, int limit) {
        super(memberName + " en fazla " + limit + " kitap ödünç alabilir. Önce iade yapılmalı!");
    }
}
