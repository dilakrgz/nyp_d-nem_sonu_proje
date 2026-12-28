package service;

import exception.BookNotAvailableException;
import exception.BookNotFoundException;
import exception.InvalidValueException;
import exception.LoanLimitExceededException;
import exception.MemberNotFoundException;
import model.Book;
import model.Borrowable;
import model.ItemStatus;
import model.Librarian;
import model.LibraryItem;
import model.Member;
import model.Person;
import model.Searchable;
import model.TextBook;
import util.CollectionUtils;
import util.DateUtils;
import util.FileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

// Kütüphane yönetim sisteminin temel işlemlerini yöneten sınıftır.
// Singleton tasarım deseni ile program boyunca tek bir Library nesnesi kullanılır.
// Ödünç alma bilgilerini tutan Loan iç sınıfını içerir.
public class Library {

    //İşlem geçmişinde tutulacak en fazla kayıt sayısı
    public static final int MAX_LOG_SIZE = 50;

    //Singleton tekil örneği
    private static Library instance;

    private final Catalog<Book> catalog;
    private final Map<Integer, Member> members;
    private final Set<Person> registeredPersons;
    private final List<Librarian> librarians;
    // İç içe koleksiyon:Üye ID-o üyenin aktif ödünç kayıtları
    private final Map<Integer, List<Loan>> memberLoans;
    private final LinkedList<String> activityLog;

    private int loanCounter;
    private boolean saving;


    //Private yapıcı dışarıdan "new Library()" çağrılamaz (Singleton)
    private Library() {
        this.catalog = new Catalog<>("Merkez Kütüphane Kataloğu");
        this.members = new HashMap<>();
        this.registeredPersons = new HashSet<>();
        this.librarians = new ArrayList<>();
        this.memberLoans = new HashMap<>();
        this.activityLog = new LinkedList<>();
        this.loanCounter = 5000;
        this.saving = false;
        initDefaultLibrarians();
    }

    //Library nesnesi oluşturulmamışsa oluşturur varsa da mevcut nesneyi döndürür
    //synchronized sayesinde birden fazla thread aynı anda nesne oluşturamaz
    public static synchronized Library getInstance() {
        if (instance == null) {
            instance = new Library();
        }
        return instance;
    }


    //Nöbetçi kütüphane görevlilerini yani labrarian ı sisteme ekler
    private void initDefaultLibrarians() {
        Librarian l1 = new Librarian(1, "Dilanur Sinem", "Karagöz", "05301112233", "G-101", "Sabah",
                LocalDate.of(2024, 9, 1), 1);
        Librarian l2 = new Librarian(2, "Saliha", "Kaplan", "05304445566", "G-102", "Akşam",
                LocalDate.of(2024, 9, 1), 2);
        librarians.add(l1);
        librarians.add(l2);
        registeredPersons.add(l1);
        registeredPersons.add(l2);
    }


     //Ödünç alma işlemini temsil eden non-static inner class
     //Library örneğine bağlıdır ve ceza hesaplamasında paket içi FineCalculator'ı kullanır
    public class Loan {

        private final int loanId;
        private final Book book;
        private final Member member;
        private LocalDate borrowDate;
        private LocalDate dueDate;
        private boolean returned;


        //Yeni ödünç kaydı oluşturur ve son teslim tarihi kitabın ödünç süresine göre hesaplanır
        public Loan(int loanId, Book book, Member member, LocalDate borrowDate, LocalDate dueDate) {
            if (loanId <= 0) {
                throw new InvalidValueException("Ödünç numarası pozitif olmalıdır.");
            }
            if (book == null || member == null) {
                throw new InvalidValueException("Kitap ve üye bilgisi boş olamaz.");
            }
            this.loanId = loanId;
            this.book = book;
            this.member = member;
            setBorrowDate(borrowDate);
            setDueDate(dueDate);
            setReturned(false);
        }

        public int getLoanId() {
            return loanId;
        }

        public Book getBook() {
            return book;
        }

        public Member getMember() {
            return member;
        }

        public LocalDate getBorrowDate() {
            return borrowDate;
        }

        public void setBorrowDate(LocalDate borrowDate) {
            if (borrowDate == null) {
                throw new InvalidValueException("Ödünç alma tarihi boş olamaz.");
            }
            this.borrowDate = borrowDate;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            if (dueDate == null || (borrowDate != null && dueDate.isBefore(borrowDate))) {
                throw new InvalidValueException("Son teslim tarihi, ödünç alma tarihinden önce olamaz.");
            }
            this.dueDate = dueDate;
        }

        public boolean isReturned() {
            return returned;
        }

        public void setReturned(boolean returned) {
            this.returned = returned;
        }


        //iade edilmemiş ve son teslim tarihi geçmişse true doner
        public boolean isOverdue() {
            return !returned && DateUtils.isOverdue(dueDate);
        }


         //gecikilen gün sayısı (gecikme yoksa 0)
        public long getOverdueDays() {
            if (!isOverdue()) {
                return 0;
            }
            return DateUtils.daysBetween(dueDate, DateUtils.today());
        }

        //paket içi FineCalculator ile hesaplanan gecikme cezası
        public double calculateFine() {
            return FineCalculator.calculate(book, getOverdueDays(), member.getMemberType());
        }

        //Dosyaya yazmak için tek satırlık metin üretir
        String toFileLine() {
            return String.join(FileManager.SEPARATOR,
                    String.valueOf(loanId), String.valueOf(book.getId()), String.valueOf(member.getId()),
                    borrowDate.toString(), dueDate.toString());
        }

        @Override
        public String toString() {
            String overdueText = isOverdue()
                    ? String.format(" | GECİKME: %d gün (Ceza: %.2f TL)", getOverdueDays(), calculateFine())
                    : " | Süresi devam ediyor";
            return String.format("Ödünç #%-5d | Kitap: %-28s (#%d) | Üye: %-20s (#%d) | Alış: %s | Son: %s%s",
                    loanId, book.getTitle(), book.getId(), member.getFullName(), member.getId(),
                    DateUtils.format(borrowDate), DateUtils.format(dueDate), overdueText);
        }
    }


    //Program açılışında kayıtları dosyalardan yükler
    //Veri dosyaları yoksa örnek başlangıç verilerini oluşturur ve kaydeder.
    public synchronized void loadOrInitData() {
        if (!FileManager.dataFilesExist()) {
            seedSampleData();
            try {
                saveAll();
                addLog("İlk çalıştırma: örnek veriler oluşturuldu ve kaydedildi.");
            } catch (IOException e) {
                addLog("Örnek veriler dosyaya yazılamadı: " + e.getMessage());
            }
            return;
        }

        try {
            List<Book> loadedBooks = FileManager.loadBooks();
            for (Book book : loadedBooks) {
                catalog.add(book);
            }
            List<Member> loadedMembers = FileManager.loadMembers();
            for (Member member : loadedMembers) {
                members.put(member.getId(), member);
                registeredPersons.add(member);
                memberLoans.put(member.getId(), new ArrayList<>());
            }
            List<String[]> loanRows = FileManager.loadLoanLines();
            for (String[] row : loanRows) {
                try {
                    int loanId = Integer.parseInt(row[0]);
                    int bookId = Integer.parseInt(row[1]);
                    int memberId = Integer.parseInt(row[2]);
                    LocalDate borrowDate = LocalDate.parse(row[3]);
                    LocalDate dueDate = LocalDate.parse(row[4]);

                    Book book = catalog.findById(bookId);
                    Member member = members.get(memberId);
                    if (book != null && member != null) {
                        Loan loan = new Loan(loanId, book, member, borrowDate, dueDate);
                        memberLoans.computeIfAbsent(memberId, k -> new ArrayList<>()).add(loan);
                        book.setStatus(ItemStatus.ODUNCTE);
                        if (loanId >= loanCounter) {
                            loanCounter = loanId + 1;
                        }
                    }
                } catch (Exception ignored) {
                    // bozuk ödünç satırı atlanır
                }
            }
            addLog("Dosyalardan " + catalog.size() + " kitap ve " + members.size() + " üye yüklendi.");
        } catch (IOException e) {
            addLog("Dosya okuma hatası, örnek verilerle başlatılıyor: " + e.getMessage());
            seedSampleData();
        }
    }


     //Sistemi doğrudan test edebilmek için hazır kitap, ders kitabı, üye ve gecikmiş ödünç verileri ekler.
    private void seedSampleData() {
        Book b1 = new Book("Suç ve Ceza", "Fyodor Dostoyevski", "İş Bankası Kültür", (short) 1866, (short) 687, 9789754589023L);
        Book b2 = new Book("Kürk Mantolu Madonna", "Sabahattin Ali", "Yapı Kredi", (short) 1943, (short) 160, 9789753638029L);
        Book b3 = new Book("Simyacı", "Paulo Coelho", "Can Yayınları", (short) 1988, (short) 184, 9789750726439L);
        Book b4 = new Book("Saatleri Ayarlama Enstitüsü", "Ahmet Hamdi Tanpınar", "Dergah Yayınları", (short) 1961, (short) 382, 9789759955762L);
        Book b5 = new Book("1984", "George Orwell", "Can Yayınları", (short) 1949, (short) 352, 9789750718533L);
        TextBook tb1 = new TextBook("Java ile Nesne Yönelimli Programlama", "Paul Deitel", "Pearson",
                (short) 2021, (short) 890, 9780134743356L, "Bilgisayar Mühendisliği", (byte) 12, 11, true);
        TextBook tb2 = new TextBook("Ayrık Matematik ve Uygulamaları", "Kenneth Rosen", "Palme Yayınevi",
                (short) 2019, (short) 950, 9780073383095L, "Matematik", (byte) 11, 8, true);
        TextBook tb3 = new TextBook("Veri Yapıları ve Algoritmalar", "Rifat Çölkesen", "Papatya Yayıncılık",
                (short) 2020, (short) 420, 9789756797082L, "Bilgisayar Mühendisliği", (byte) 12, 6, false);

        for (Book b : new Book[]{b1, b2, b3, b4, b5, tb1, tb2, tb3}) {
            catalog.add(b);
        }

        Member m1 = new Member("Ayşe", "Yılmaz", "05321234567", Member.STUDENT);
        Member m2 = new Member("Mehmet", "Demir", "05429876543", Member.STANDARD);
        Member m3 = new Member("Zeynep", "Kaya", "05553334455", Member.STUDENT);
        for (Member m : new Member[]{m1, m2, m3}) {
            addMember(m);
        }

        //Geciken kitaplar menüsünün test edilebilmesi için geçmiş tarihli 2 örnek ödünç kaydı
        try {
            b2.borrow();
            Loan overdue1 = new Loan(loanCounter++, b2, m1,
                    DateUtils.today().minusDays(20), DateUtils.today().minusDays(6));
            memberLoans.get(m1.getId()).add(overdue1);

            tb1.borrow();
            Loan overdue2 = new Loan(loanCounter++, tb1, m2,
                    DateUtils.today().minusDays(18), DateUtils.today().minusDays(11));
            memberLoans.get(m2.getId()).add(overdue2);
        } catch (BookNotAvailableException ignored) {
            // Başlangıç verisinde oluşmaz
        }
    }

     // Tüm kitapları, üyeleri ve aktif ödünç kayıtlarını dosyalara kaydeder
    // Dosyaya yazma sırasında hata oluşursa IOException fırlatabilir.
    // finally bloğu, hata oluşsa bile saving değişkenini false yapar.
    public synchronized void saveAll() throws IOException {
        saving = true;
        try {
            FileManager.saveBooks(catalog.getAll());
            FileManager.saveMembers(new ArrayList<>(members.values()));
            List<String> loanLines = new ArrayList<>();
            for (Loan loan : getAllActiveLoans()) {
                loanLines.add(loan.toFileLine());
            }
            FileManager.saveLoanLines(loanLines);
            addLog("Tüm veriler dosyalara kaydedildi.");
        } finally {
            saving = false;
        }
    }

    public boolean isSaving() {
        return saving;
    }



    //Kataloğa yeni kitap (Book veya TextBook) ekler
    public synchronized boolean addBook(Book book) {
        boolean added = catalog.add(book);
        if (added) {
            addLog("Kitap eklendi: " + book.getSummary());
        }
        return added;
    }


    //Mevcut kitabı ID üzerinden günceller
    public synchronized boolean updateBook(Book updated) {
        boolean ok = catalog.replace(updated);
        if (ok) {
            addLog("Kitap güncellendi: " + updated.getSummary());
        }
        return ok;
    }


    //Ödünçte olmayan bir kitabı katalogdan siler (Catalog.removeById)
    public synchronized boolean removeBook(int bookId) throws BookNotFoundException, BookNotAvailableException {
        Book book = findBookById(bookId);
        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Ödünçte olan kitap silinemez! Önce iade alınmalıdır.");
        }
        boolean removed = catalog.removeById(bookId);
        if (removed) {
            addLog("Kitap silindi: #" + bookId + " " + book.getTitle());
        }
        return removed;
    }


    //ID ile kitap bulur bulamazsa BookNotFoundException fırlatır
    public synchronized Book findBookById(int bookId) throws BookNotFoundException {
        Book book = catalog.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Kitap bulunamadı! ID: " + bookId);
        }
        return book;
    }

    public synchronized List<Book> getAllBooks() {
        return catalog.getAll();
    }

    // Book ve TextBook nesnelerini ortak üst sınıf olan LibraryItem türündeki bir listede bir araya getirir ve döndürür.
    public synchronized List<LibraryItem> getAllItemsPolymorphic() {
        List<LibraryItem> items = new ArrayList<>();
        items.addAll(catalog.getAll());
        return items;
    }


     //1. overload: Başlık, yazar ve ders adında arar
     //Searchable interface referansı kullanır
    public synchronized List<Book> searchBooks(String keyword) {
        return searchBooks(keyword, false);
    }

    //2. overload authorOnly true ise yalnızca yazar adında, false ise tüm alanlarda arar.

    public synchronized List<Book> searchBooks(String keyword, boolean authorOnly) {
        List<Book> matches = new ArrayList<>();
        for (Book book : catalog.getAll()) {
            Searchable searchable = book; // Interface referansı kullanımı
            boolean found = authorOnly ? searchable.matchesAuthor(keyword) : searchable.matchesKeyword(keyword);
            if (found) {
                matches.add(book);
            }
        }
        return matches;
    }


    //Stream API ile yalnızca müsait kitapları döndürür (BONUS:lambda/Stream)

    public synchronized List<Book> getAvailableBooks() {
        return catalog.filter(Book::isAvailable);
    }


    //Kullanıcı seçimine göre kitapları sıralar (Comparator / Comparable)
    public synchronized List<Book> getSortedBooks(int sortOption) {
        switch (sortOption) {
            case 1:
                return catalog.sortedCopy(BookComparators.BY_TITLE);
            case 2:
                return catalog.sortedCopy(BookComparators.BY_YEAR);
            case 3:
                return catalog.sortedCopy(BookComparators.BY_AUTHOR);
            case 4:
                return catalog.sortedCopy(BookComparators.BY_PAGE_COUNT);
            case 5:
            default:
                return catalog.naturalSortedCopy();
        }
    }



     //Yeni üye ekler HashSet&lt;Person&gt; (equals/hashCode) sayesinde aynı telefon numarasıyla ikinci kayıt engellenir
    public synchronized void addMember(Member member) {
        if (member == null) {
            throw new InvalidValueException("Üye bilgisi boş olamaz.");
        }
        if (registeredPersons.contains(member)) {
            throw new InvalidValueException("Bu telefon numarası zaten sistemde kayıtlı: " + member.getPhone());
        }
        registeredPersons.add(member);
        members.put(member.getId(), member);
        memberLoans.put(member.getId(), new ArrayList<>());
        addLog("Yeni üye eklendi: #" + member.getId() + " " + member.getFullName());
    }


    //Üye numarasıyla üye bulur yoksa MemberNotFoundException fırlatır
    public synchronized Member findMemberById(int memberId) throws MemberNotFoundException {
        Member member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException(memberId);
        }
        return member;
    }

    //Mevcut üyenin aktiflik durumunu günceller (HashMap.replace kullanımı)
    public synchronized void setMemberActive(int memberId, boolean active) throws MemberNotFoundException {
        Member member = findMemberById(memberId);
        member.setActive(active);
        members.replace(memberId, member);
        addLog("Üye durumu güncellendi: #" + memberId + " -> " + (active ? "Aktif" : "Pasif"));
    }

    public synchronized List<Member> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    public synchronized List<Librarian> getLibrarians() {
        return new ArrayList<>(librarians);
    }

    //Member ve Librarian nesnelerini ortak üst sınıf olan Person türündeki bir listede bir araya getirir ve döndürür
    public synchronized List<Person> getAllPeoplePolymorphic() {
        List<Person> people = new ArrayList<>();
        people.addAll(librarians);
        //Üyelerin ID numaralarını dolaşarak üyeleri listeye ekler
        for (Integer memberId : members.keySet()) {
            people.add(members.get(memberId));
        }
        return people;
    }

    // Kitabı varsayılan ödünç süresine göre ödünç verir.
    // synchronized ile eş zamanlı ödünç alma işlemlerini kontrol eder.
    // Overloading kullanarak üç parametreli borrowBook metodunu çağırır.

    public synchronized Loan borrowBook(int bookId, int memberId)
            throws BookNotFoundException, MemberNotFoundException, BookNotAvailableException {
        Book book = findBookById(bookId);
        return borrowBook(bookId, memberId, book.getLoanPeriodDays());
    }


    public synchronized Loan borrowBook(int bookId, int memberId, int loanDays)
            throws BookNotFoundException, MemberNotFoundException, BookNotAvailableException {
        if (loanDays < 1 || loanDays > 60) {
            throw new InvalidValueException("Ödünç süresi 1 ile 60 gün arasında olmalıdır.");
        }
        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);

        List<Loan> activeForMember = memberLoans.computeIfAbsent(memberId, k -> new ArrayList<>());
        if (activeForMember.size() >= member.getBorrowLimit()) {
            throw new LoanLimitExceededException(member.getFullName(), member.getBorrowLimit());
        }

        // Interface referansı ile polimorfik çağrı (Borrowable)
        Borrowable borrowable = book;
        borrowable.borrow();

        LocalDate today = DateUtils.today();
        LocalDate dueDate = DateUtils.addDays(today, loanDays);
        Loan loan = new Loan(loanCounter++, book, member, today, dueDate);
        activeForMember.add(loan);

        addLog("Ödünç verildi: #" + bookId + " '" + book.getTitle() + "' -> " + member.getFullName()
                + " (Son teslim: " + DateUtils.format(dueDate) + ")");
        return loan;
    }

    // Ödünç alınan kitabı iade alır ve varsa gecikme cezasını döndürür.Gecikme yoksa 0.0 döndürür
   // Kitap bulunamazsa veya ödünçte değilse BookNotFoundException fırlatır.
    public synchronized double returnBook(int bookId) throws BookNotFoundException {
        Book book = findBookById(bookId);
        Loan activeLoan = null;
        List<Loan> ownerList = null;

        // İç içe koleksiyon üzerinde values() ile dolaşma+anlamlı BREAK kullanımı
        outer:
        for (List<Loan> loans : memberLoans.values()) {
            for (Loan loan : loans) {
                if (loan.getBook().getId() == bookId && !loan.isReturned()) {
                    activeLoan = loan;
                    ownerList = loans;
                    break outer;
                }
            }
        }

        if (activeLoan == null) {
            throw new BookNotFoundException("Bu kitap şu anda ödünçte görünmüyor! ID: " + bookId);
        }

        double fine = activeLoan.calculateFine();
        activeLoan.setReturned(true);
        ownerList.remove(activeLoan);
        book.returnItem();

        addLog(String.format("İade alındı: #%d '%s' (%s) - Ceza: %.2f TL",
                bookId, book.getTitle(), activeLoan.getMember().getFullName(), fine));
        return fine;
    }


     //Tüm aktif ödünç kayıtlarını tek bir listede döndürür.
    public synchronized List<Loan> getAllActiveLoans() {
        List<Loan> all = new ArrayList<>();
        for (List<Loan> loans : memberLoans.values()) {
            all.addAll(loans);
        }
        return all;
    }


    //Gecikmiş tüm ödünç kayıtlarını Stream + lambda ile filtreler.
    public synchronized List<Loan> getOverdueLoans() {
        return getAllActiveLoans().stream()
                .filter(Loan::isOverdue)
                .toList();
    }


    //Belirli bir üyenin aktif ödünç kayıtlarını döndürür.
    public synchronized List<Loan> getLoansForMember(int memberId) {
        return new ArrayList<>(memberLoans.getOrDefault(memberId, Collections.emptyList()));
    }




    //TreeMap kullanarak yazar adına göre alfabetik kitap sayım haritası üretir.
    public synchronized Map<String, Integer> getBookCountByAuthor() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Book book : catalog.getAll()) {
            Integer current = counts.getOrDefault(book.getAuthor(), 0); // Integer wrapper
            counts.put(book.getAuthor(), current + 1);
        }
        return counts;
    }


    //Tüm kitapların ortalama sayfa sayısını hesaplar
    public synchronized double getAveragePageCount() {
        if (catalog.size() == 0) {
            return 0.0;
        }
        List<Integer> pages = catalog.mapTo(book -> Integer.valueOf(book.getPageCount()));
        double total = CollectionUtils.sum(pages);
        return total / catalog.size();
    }


     //Geciken kitaplardaki toplam ceza tutarını hesaplar (Double wrapper + wildcard sum)
    public synchronized double getTotalOverdueFine() {
        List<Double> fines = new ArrayList<>();
        for (Loan loan : getOverdueLoans()) {
            fines.add(Double.valueOf(loan.calculateFine()));
        }
        return CollectionUtils.sum(fines);
    }


    //Kütüphanedeki ödünçte olma oranını yüzde olarak döndürür
    public synchronized double getBorrowedPercentage() {
        int total = catalog.size();
        if (total == 0) {
            return 0.0;
        }
        long borrowed = catalog.getAll().stream().filter(b -> !b.isAvailable()).count();
        return (borrowed * 100.0) / total;
    }


    //Paket içi FineCalculator'ın 2 boyutlu ceza çarpan tablosunu metin olarak sunar
    public String getFineTableDescription() {
        return FineCalculator.describeTable();
    }


    //İşlem geçmişine tarih-saat damgalı satır ekler
    public synchronized void addLog(String message) {
        activityLog.addFirst("[" + DateUtils.nowAsText() + "] " + message);
        while (activityLog.size() > MAX_LOG_SIZE) {
            activityLog.removeLast();
        }
    }

    public synchronized List<String> getRecentLogs() {
        return new ArrayList<>(activityLog);
    }
}
