package thread;

import exception.BookNotAvailableException;
import exception.BookNotFoundException;
import exception.LoanLimitExceededException;
import exception.MemberNotFoundException;
import service.Library;
import util.ConsoleColors;

// Aynı kitabı eş zamanlı olarak ödünç almaya çalışan kişileri simüle eder.
// Runnable interface'i kullanılarak thread üzerinde çalıştırılabilir.
// borrowBook metodundaki synchronized sayesinde yarış durumu önlenir.
// Kitap ödünç alındıktan sonra diğer istekler BookNotAvailableException alır.
public class ConcurrentBorrowTask implements Runnable {

    private final String deskName;
    private final int bookId;
    private final int memberId;
    private boolean succeeded;
    private String resultMessage;

    /**
     * @param deskName simülasyondaki masa/görevli adı örenğin "Masa-1"
     * @param bookId   ödünç alınmak istenen kitabın ID si
     * @param memberId ödünç alacak üyenin ID si
     */
    public ConcurrentBorrowTask(String deskName, int bookId, int memberId) {
        this.deskName = deskName;
        this.bookId = bookId;
        this.memberId = memberId;
        this.succeeded = false;
        this.resultMessage = "";
    }
    @Override
    public void run() {
        try {
            //İki masanın gerçekten aynı anda yarışması için kısa gecikme
            Thread.sleep(100);
            Library.Loan loan = Library.getInstance().borrowBook(bookId, memberId);
            succeeded = true;
            resultMessage = ConsoleColors.success(deskName + " (Üye #" + memberId
                    + "): Kitap ödünç alındı -> Ödünç #" + loan.getLoanId());
        } catch (BookNotAvailableException e) {
            resultMessage = ConsoleColors.warning(deskName + " (Üye #" + memberId
                    + "): Kitap verilemedi -> " + e.getMessage());
        } catch (BookNotFoundException | MemberNotFoundException | LoanLimitExceededException e) {
            resultMessage = ConsoleColors.error(deskName + ": İşlem hatası -> " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            resultMessage = ConsoleColors.error(deskName + ": İşlem kesintiye uğradı.");
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public String getResultMessage() {
        return resultMessage;
    }
}
