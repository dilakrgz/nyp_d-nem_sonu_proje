package app;

import exception.BookNotAvailableException;
import exception.BookNotFoundException;
import exception.InvalidValueException;
import exception.LoanLimitExceededException;
import exception.MemberNotFoundException;
import model.Book;
import model.Librarian;
import model.LibraryItem;
import model.Member;
import model.Person;
import model.TextBook;
import service.Library;
import thread.ConcurrentBorrowTask;
import thread.OverdueMonitorThread;
import util.CollectionUtils;
import util.ConsoleColors;
import util.DateUtils;
import util.InputHelper;

import java.io.IOException;
import java.util.List;
import java.util.Map;

 //Kütüphane Yönetim Sisteminin ana sınıfıdır ve tüm menü akışını yönetir

public class LibraryApp {

    private final Library library;
    private final OverdueMonitorThread overdueMonitor;

    public LibraryApp() {
        this.library = Library.getInstance();
        this.overdueMonitor = new OverdueMonitorThread(30_000L);
    }


    //Programın giriş noktasıdır
    public static void main(String[] args) {
        LibraryApp app = new LibraryApp();
        app.start();
    }


     //Verileri yükler, arka plan gecikme tarayıcısını başlatır ve ana menü döngüsünü çalıştırır
    //finally bloğunda arka plan thread'i join() ile beklenip Scanner kapatılır

    public void start() {
        library.loadOrInitData();
        overdueMonitor.start();

        printWelcomeBanner();

        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = InputHelper.readInt(ConsoleColors.info("Seçiminiz (0-11): "), 0, 11);
                System.out.println();

                switch (choice) {
                    case 1:
                        handleAddBook();
                        break;
                    case 2:
                        handleListBooks();
                        break;
                    case 3:
                        handleSearchBooks();
                        break;
                    case 4:
                        handleAddMember();
                        break;
                    case 5:
                        handleBorrowBook();
                        break;
                    case 6:
                        handleReturnBook();
                        break;
                    case 7:
                        handleShowOverdueBooks();
                        break;
                    case 8:
                        handleSortBooks();
                        break;
                    case 9:
                        handleSaveData();
                        break;
                    case 10:
                        handleReportsAndPeople();
                        break;
                    case 11:
                        handleConcurrentBorrowDemo();
                        break;
                    case 0:
                        running = false;
                        handleExit();
                        break;
                    default:
                        System.out.println(ConsoleColors.error("Geçersiz seçim!"));
                }

                if (running) {
                    InputHelper.waitForEnter();
                }
            }
        } finally {
            stopBackgroundMonitor();
            InputHelper.close();
        }
    }

    private void printWelcomeBanner() {
        System.out.println(ConsoleColors.title("================================================================="));
        System.out.println(ConsoleColors.title("           BMT-209 KÜTÜPHANE YÖNETİM SİSTEMİ           "));
        System.out.println(ConsoleColors.title("================================================================="));
        System.out.println(" Tarih: " + DateUtils.format(DateUtils.today())
                + " | Kayıtlı Kitap: " + library.getAllBooks().size()
                + " | Kayıtlı Üye: " + library.getAllMembers().size());
        int overdueCount = library.getOverdueLoans().size();
        if (overdueCount > 0) {
            System.out.println(" " + ConsoleColors.warning("Dikkat: Şu anda " + overdueCount + " adet gecikmiş kitap var!"));
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println(ConsoleColors.title("--------------------------- ANA MENÜ ----------------------------"));
        System.out.println("  1. Kitap ekle (Normal Kitap / Ders Kitabı)");
        System.out.println("  2. Kitapları listele");
        System.out.println("  3. Kitap ara (başlık / yazar / genel)");
        System.out.println("  4. Üye ekle");
        System.out.println("  5. Kitap ödünç ver");
        System.out.println("  6. Kitap iade al");
        System.out.println("  7. Geciken kitapları göster");
        System.out.println("  8. Kitapları sırala (başlık / yıl / yazar / sayfa / ID)");
        System.out.println("  9. Verileri dosyaya kaydet");
        System.out.println(" 10. Üyeler, görevliler ve kütüphane istatistikleri");
        System.out.println(" 11. Eş zamanlı ödünç alma testi (Thread & synchronized)");
        System.out.println("  0. Çıkış");
        System.out.println(ConsoleColors.title("-----------------------------------------------------------------"));
    }


    private void handleAddBook() {
        System.out.println(ConsoleColors.title("--- YENİ KİTAP EKLE ---"));
        int type = InputHelper.readInt("Kitap türü (1: Normal Kitap, 2: Ders Kitabı): ", 1, 2);

        String title = InputHelper.readString("Kitap başlığı: ");
        String author = InputHelper.readString("Yazar adı: ");
        String publisher = InputHelper.readOptional("Yayınevi (boş bırakılabilir): ");
        short year = (short) InputHelper.readInt("Basım yılı (" + LibraryItem.MIN_YEAR + "-" + DateUtils.today().getYear() + "): ",
                LibraryItem.MIN_YEAR, DateUtils.today().getYear());
        short pages = (short) InputHelper.readInt("Sayfa sayısı (1-" + Book.MAX_PAGE_COUNT + "): ", 1, Book.MAX_PAGE_COUNT);
        long isbn = InputHelper.readLong("ISBN (13 haneli, bilinmiyorsa 0): ");

        try {
            Book newBook;
            if (type == 2) {
                String subject = InputHelper.readString("Ders adı (ör: Matematik): ");
                byte grade = (byte) InputHelper.readInt("Sınıf düzeyi (1-12): ", 1, TextBook.MAX_GRADE);
                int edition = InputHelper.readInt("Baskı numarası (1-50): ", 1, 50);
                boolean hasAnswerKey = InputHelper.readYesNo("Cevap anahtarı var mı?");
                newBook = new TextBook(title, author, publisher, year, pages, isbn, subject, grade, edition, hasAnswerKey);
            } else {
                newBook = new Book(title, author, publisher, year, pages, isbn);
            }

            if (library.addBook(newBook)) {
                System.out.println(ConsoleColors.success("Kitap eklendi: " + newBook.getSummary()));
            }
        } catch (InvalidValueException e) {
            System.out.println(ConsoleColors.error("Geçersiz bilgi: " + e.getMessage()));
        } catch (Exception e) {
            System.out.println(ConsoleColors.error("Kitap eklenirken beklenmeyen hata: " + e.getMessage()));
        }
    }



    private void handleListBooks() {
        System.out.println(ConsoleColors.title("--- TÜM KİTAPLAR ---"));
        int filter = InputHelper.readInt("Listeleme seçimi (1: Tümü, 2: Sadece Müsaitler): ", 1, 2);
        List<Book> list = (filter == 2) ? library.getAvailableBooks() : library.getAllBooks();

        System.out.println(ConsoleColors.info(String.format("     %-12s %-6s %-32s %-22s %-5s %-8s",
                "TÜR", "ID", "BAŞLIK", "YAZAR", "YIL", "DURUM")));
        CollectionUtils.printNumbered(list, "Listelenecek kitap bulunamadı.");
        System.out.println("Toplam gösterilen: " + CollectionUtils.countAll(list));
    }


    private void handleSearchBooks() {
        System.out.println(ConsoleColors.title("--- KİTAP ARA ---"));
        int mode = InputHelper.readInt("Arama türü (1: Başlık/Yazar/Ders Genel, 2: Sadece Yazar): ", 1, 2);
        String keyword = InputHelper.readString("Aranacak kelime: ");

        List<Book> results = (mode == 2) ? library.searchBooks(keyword, true) : library.searchBooks(keyword);
        CollectionUtils.printNumbered(results, "'" + keyword + "' ile eşleşen kitap bulunamadı.");
    }


    private void handleAddMember() {
        System.out.println(ConsoleColors.title("--- YENİ ÜYE EKLE ---"));
        String firstName = InputHelper.readString("Ad: ");
        String lastName = InputHelper.readString("Soyad: ");
        String phone = InputHelper.readString("Telefon (05XXXXXXXXX): ");
        char type = InputHelper.readChar("Üye türü (O: Öğrenci [limit 3], S: Standart [limit 5]): ", "OS");

        try {
            Member member = new Member(firstName, lastName, phone, type);
            library.addMember(member);
            System.out.println(ConsoleColors.success("Üye kaydedildi: " + member));
        } catch (InvalidValueException e) {
            System.out.println(ConsoleColors.error("Üye eklenemedi: " + e.getMessage()));
        }
    }


    private void handleBorrowBook() {
        System.out.println(ConsoleColors.title("--- KİTAP ÖDÜNÇ VER ---"));
        List<Book> available = library.getAvailableBooks();
        if (available.isEmpty()) {
            System.out.println(ConsoleColors.warning("Şu anda ödünç verilebilecek müsait kitap yok."));
            return;
        }
        System.out.println(ConsoleColors.info("Müsait Kitaplar:"));
        CollectionUtils.printNumbered(available, "");

        System.out.println(ConsoleColors.info("\nKayıtlı Üyeler:"));
        CollectionUtils.printNumbered(library.getAllMembers(), "Kayıtlı üye yok.");

        int bookId = InputHelper.readInt("\nÖdünç verilecek kitap ID: ");
        int memberId = InputHelper.readInt("Ödünç alacak üye ID: ");

        try {
            Library.Loan loan = library.borrowBook(bookId, memberId);
            System.out.println(ConsoleColors.success("Ödünç işlemi tamamlandı!"));
            System.out.println("  " + loan);
        } catch (BookNotFoundException | MemberNotFoundException e) {
            System.out.println(ConsoleColors.error("Kayıt bulunamadı: " + e.getMessage()));
        } catch (BookNotAvailableException e) {
            System.out.println(ConsoleColors.warning("Kitap müsait değil: " + e.getMessage()));
        } catch (LoanLimitExceededException e) {
            System.out.println(ConsoleColors.warning("Limit aşıldı: " + e.getMessage()));
        } catch (Exception e) {
            System.out.println(ConsoleColors.error("Beklenmeyen hata: " + e.getMessage()));
        }
    }


    private void handleReturnBook() {
        System.out.println(ConsoleColors.title("--- KİTAP İADE AL ---"));
        List<Library.Loan> activeLoans = library.getAllActiveLoans();
        if (activeLoans.isEmpty()) {
            System.out.println(ConsoleColors.info("Şu anda ödünçte kitap bulunmuyor."));
            return;
        }
        CollectionUtils.printNumbered(activeLoans, "");
        int bookId = InputHelper.readInt("\nİade alınacak kitabın ID'si: ");

        try {
            double fine = library.returnBook(bookId);
            System.out.println(ConsoleColors.success("Kitap iade alındı."));
            if (fine > 0) {
                System.out.println(ConsoleColors.warning(String.format("Gecikme cezası: %.2f TL", fine)));
            } else {
                System.out.println(ConsoleColors.success("Zamanında teslim edildi, gecikme cezası yok."));
            }
        } catch (BookNotFoundException e) {
            System.out.println(ConsoleColors.error(e.getMessage()));
        }
    }


    private void handleShowOverdueBooks() {
        System.out.println(ConsoleColors.title("--- GECİKEN KİTAPLAR ---"));
        List<Library.Loan> overdue = library.getOverdueLoans();
        CollectionUtils.printNumbered(overdue, "Harika! Şu anda geciken kitap bulunmuyor.");

        if (!overdue.isEmpty()) {
            System.out.println(ConsoleColors.warning(
                    String.format("\nToplam gecikme cezası: %.2f TL", library.getTotalOverdueFine())));
        }
        System.out.println(ConsoleColors.info("\nUygulanan Ceza Çarpan Tablosu (2D Dizi):"));
        System.out.print(library.getFineTableDescription());
        System.out.println(ConsoleColors.info("Son arka plan taraması: " + overdueMonitor.getLastCheckTime()
                + " (" + overdueMonitor.getLastOverdueCount() + " geciken kayıt)"));
    }


    private void handleSortBooks() {
        System.out.println(ConsoleColors.title("--- KİTAPLARI SIRALA ---"));
        System.out.println("  1. Başlığa göre (A-Z)");
        System.out.println("  2. Basım yılına göre (eskiden yeniye)");
        System.out.println("  3. Yazar adına göre (A-Z)");
        System.out.println("  4. Sayfa sayısına göre (azdan çoğa)");
        System.out.println("  5. ID'ye göre (doğal sıralama - Comparable)");
        int option = InputHelper.readInt("Sıralama ölçütü (1-5): ", 1, 5);

        List<Book> sorted = library.getSortedBooks(option);
        CollectionUtils.printNumbered(sorted, "Sıralanacak kitap yok.");
    }


    private void handleSaveData() {
        System.out.println(ConsoleColors.title("--- VERİLERİ DOSYAYA KAYDET ---"));
        try {
            library.saveAll();
            System.out.println(ConsoleColors.success("Kitaplar, üyeler ve ödünç kayıtları 'data' klasörüne kaydedildi."));
        } catch (IOException e) {
            System.out.println(ConsoleColors.error("Dosya kaydetme hatası: " + e.getMessage()));
        }
    }


    private void handleReportsAndPeople() {
        System.out.println(ConsoleColors.title("--- ÜYELER, GÖREVLİLER VE İSTATİSTİKLER ---"));

        // Dinamik çok biçimlilik yani Person referansıyla Member ve Librarian bir arada
        System.out.println(ConsoleColors.info("Sistemdeki Kişiler (Polimorfik Person Listesi):"));
        for (Person person : library.getAllPeoplePolymorphic()) {
            String extra = "";
            if (person instanceof Librarian) {
                Librarian lib = (Librarian) person; // instanceof + downcasting
                extra = " [Masa #" + lib.getDeskNo() + "]";
            }
            System.out.println("  - " + person + " (Limit: " + person.getBorrowLimit() + ")" + extra);
        }

        // LibraryItem referansıyla Book ve TextBook bir arada
        System.out.println(ConsoleColors.info("\nMateryal Türleri ve Günlük Ceza Oranları (Polimorfik LibraryItem):"));
        List<LibraryItem> items = library.getAllItemsPolymorphic();
        for (LibraryItem item : items) {
            System.out.println(String.format("  - %-48s | Tür: %-12s | Günlük Ceza: %.2f TL | Yaş: %d yıl",
                    item.getSummary(), item.getItemType(), item.getDailyFineRate(), item.getAge()));
        }

        LibraryItem newestById = CollectionUtils.findMax(items);
        System.out.println(ConsoleColors.info("\nÖzet İstatistikler:"));
        System.out.printf("  Toplam kitap sayısı    : %d%n", library.getAllBooks().size());
        System.out.printf("  Ödünçte olma oranı     : %%%.1f%n", library.getBorrowedPercentage());
        System.out.printf("  Ortalama sayfa sayısı  : %.1f%n", library.getAveragePageCount());
        if (newestById != null) {
            System.out.println("  En yüksek ID'li kayıt  : " + newestById.getSummary());
        }

        System.out.println(ConsoleColors.info("\nYazarlara Göre Kitap Sayısı (TreeMap):"));
        Map<String, Integer> byAuthor = library.getBookCountByAuthor();
        CollectionUtils.printMap(byAuthor, "YAZAR", "ADET");

        System.out.println(ConsoleColors.info("\nSon İşlemler (LinkedList):"));
        List<String> logs = library.getRecentLogs();
        int limit = Math.min(logs.size(), 6);
        for (int i = 0; i < limit; i++) {
            System.out.println("  " + logs.get(i));
        }
    }


    /*
     burada iki farklı görevli masasının aynı müsait kitabı aynı anda ödünç almaya
     çalışmasını iki ayrı Thread ile simüle eder ve join() ile bekler
     */
    private void handleConcurrentBorrowDemo() {
        System.out.println(ConsoleColors.title("--- EŞ ZAMANLI ÖDÜNÇ ALMA TESTİ (THREAD & SYNCHRONIZED) ---"));
        List<Book> available = library.getAvailableBooks();
        List<Member> members = library.getAllMembers();

        if (available.isEmpty() || members.size() < 2) {
            System.out.println(ConsoleColors.warning("Simülasyon için en az 1 müsait kitap ve 2 üye gerekir."));
            return;
        }

        Book targetBook = available.get(0);
        Member firstMember = members.get(0);
        Member secondMember = members.get(1);

        System.out.println("Senaryo: İki farklı görevli masası AYNI anda '" + targetBook.getTitle()
                + "' (#" + targetBook.getId() + ") kitabını ödünç vermeye çalışıyor...");

        ConcurrentBorrowTask task1 = new ConcurrentBorrowTask("Masa-1", targetBook.getId(), firstMember.getId());
        ConcurrentBorrowTask task2 = new ConcurrentBorrowTask("Masa-2", targetBook.getId(), secondMember.getId());

        Thread t1 = new Thread(task1, "Masa-1-Thread");
        Thread t2 = new Thread(task2, "Masa-2-Thread");

        t1.start();
        t2.start();

        try {
            // İki thread'in bitmesini join() ile bekliyoruz
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(ConsoleColors.error("Simülasyon beklerken kesildi."));
            return;
        }

        System.out.println("\nSonuçlar:");
        System.out.println("  " + task1.getResultMessage());
        System.out.println("  " + task2.getResultMessage());
        System.out.println(ConsoleColors.info(
                "Açıklama: borrowBook() synchronized olduğu için kitabı yalnızca 1 masa alabildi; veri tutarlılığı korundu."));
    }



    private void handleExit() {
        if (InputHelper.readYesNo("Çıkmadan önce veriler dosyaya kaydedilsin mi?")) {
            handleSaveData();
        }
        System.out.println(ConsoleColors.success("Kütüphane Yönetim Sistemi kapatılıyor. İyi günler!"));
    }

    private void stopBackgroundMonitor() {
        overdueMonitor.stopMonitor();
        try {
            overdueMonitor.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
