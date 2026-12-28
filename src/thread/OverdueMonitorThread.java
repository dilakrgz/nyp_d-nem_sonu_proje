package thread;

import service.Library;
import util.DateUtils;

import java.util.List;

// Arka planda belirli aralıklarla geciken kitapları kontrol eder.
// Thread sınıfından kalıtım alınarak oluşturulmuştur.
// sleep() ile belirli süre bekler, InterruptedException ile kesintileri yönetir.
// Program kapanırken stopMonitor() ve join() ile güvenli şekilde sonlandırılır.
public class OverdueMonitorThread extends Thread {

    // Tarama aralığı milisaniye cinsinden tutulur.
    private final long intervalMillis;

    // Thread'in çalışmaya devam edip etmeyeceğini belirler.
    private volatile boolean running;
    private int lastOverdueCount;
    private String lastCheckTime;

    /**
     * @param intervalMillis iki tarama arasındaki bekleme süresi
     */
    public OverdueMonitorThread(long intervalMillis) {
        super("GecikmeTakipThread");
        this.intervalMillis = intervalMillis;
        this.running = true;
        this.lastOverdueCount = 0;
        this.lastCheckTime = "-";
        // JVM kapanırken bu thread'in programı kilitlememesi için daemon yapılabilir;
        // yine de çıkışta stopMonitor() + join() ile temiz kapatıyoruz.
        setDaemon(true);
    }

    @Override
    public void run() {
        Library library = Library.getInstance();
        while (running) {
            List<Library.Loan> overdue = library.getOverdueLoans();
            lastOverdueCount = overdue.size();
            lastCheckTime = DateUtils.nowAsText();

            if (!overdue.isEmpty()) {
                library.addLog("Arka plan taraması: " + overdue.size() + " adet gecikmiş kitap tespit edildi.");
            }

            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                // Program kapanırken interrupt gönderildiğinde döngüden temiz çıkılır
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Thread'in çalışmasını durdurur ve uyuyorsa uyandırır.
     */
    public void stopMonitor() {
        running = false;
        interrupt();
    }

    public int getLastOverdueCount() {
        return lastOverdueCount;
    }

    public String getLastCheckTime() {
        return lastCheckTime;
    }
}
