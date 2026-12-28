package util;

import model.Book;
import model.ItemStatus;
import model.Member;
import model.TextBook;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Verilerin metin dosyalarına kaydedilmesini ve geri okunmasını sağlar.
// Dosyaya yazmak için FileWriter ve BufferedWriter kullanılır.
// Kitap ve ödünç kayıtları Scanner ile okunur.
// Üye bilgileri BufferedReader ve FileReader ile okunur.
// File.separator ile işletim sistemine uygun dosya yolları oluşturulur.
public final class FileManager {

    public static final String DATA_DIR = "data";
    // Dosyalardaki alan ayırıcı karakter
    public static final String SEPARATOR = ";";

    private static final String BOOKS_FILE = DATA_DIR + File.separator + "books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + File.separator + "members.txt";
    private static final String LOANS_FILE = DATA_DIR + File.separator + "loans.txt";

    private FileManager() {
    }


    //kitap dosyası mevcutsa true (ilk çalıştırma kontrolü için) doner

    public static boolean dataFilesExist() {
        return new File(BOOKS_FILE).exists();
    }

    // Veri klasörü yoksa oluşturur
    private static void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    //Metindeki ayırıcı karakteri temizler, böylece dosya biçimi bozulmaz
    private static String clean(String text) {
        return text.replace(SEPARATOR, ",");
    }



    //Kitap listesini dosyaya yazar. "throws IOException" ile hata çağırana iletilir
    public static void saveBooks(List<? extends Book> books) throws IOException {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKS_FILE, StandardCharsets.UTF_8))) {
            writer.write("# TUR;ID;BASLIK;YAZAR;YAYINEVI;YIL;SAYFA;ISBN;DURUM;EKLENME;[DERS;SINIF;BASKI;CEVAP_ANAHTARI]");
            writer.newLine();
            for (Book book : books) {
                writer.write(bookToLine(book));
                writer.newLine();
            }
        }
    }


    //Kitabı dosya satırına çevirir. instanceof ile tür denetimi yapılıp TextBook'a güvenli downcasting uygulanır.
    private static String bookToLine(Book book) {
        String base = String.join(SEPARATOR,
                String.valueOf(book.getId()), clean(book.getTitle()), clean(book.getAuthor()),
                clean(book.getPublisher()), String.valueOf(book.getPublicationYear()),
                String.valueOf(book.getPageCount()), String.valueOf(book.getIsbn()),
                book.getStatus().name(), book.getAddedDate().toString());

        if (book instanceof TextBook) {
            TextBook textBook = (TextBook) book; // downcasting
            return "TEXTBOOK" + SEPARATOR + base + SEPARATOR + clean(textBook.getSubject()) + SEPARATOR
                    + textBook.getGradeLevel() + SEPARATOR + textBook.getEdition() + SEPARATOR
                    + textBook.isHasAnswerKey();
        }
        return "BOOK" + SEPARATOR + base;
    }

    //Kitapları Scanner ile okur.hasNextLine() kontrolü sayesinde NoSuchElementException oluşmaz. Bozuk satırlar atlanır, program durmaz.

    public static List<Book> loadBooks() throws IOException {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOKS_FILE);
        if (!file.exists()) {
            return books;
        }
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            int lineNo = 0;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                lineNo++;
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // boş ve yorum satırlarını atla
                }
                try {
                    books.add(parseBook(line));
                } catch (NumberFormatException e) {          // önce özel istisna
                    System.out.println(ConsoleColors.warning("books.txt " + lineNo + ". satırda sayı hatası, atlandı."));
                } catch (Exception e) {                      // sonra genel istisna
                    System.out.println(ConsoleColors.warning("books.txt " + lineNo + ". satır okunamadı: " + e.getMessage()));
                }
            }
        }
        return books;
    }

    //Tek bir satırı Book ya da TextBook nesnesine çevirir
    private static Book parseBook(String line) {
        String[] p = line.split(SEPARATOR);
        int id = Integer.parseInt(p[1]);
        short year = Short.parseShort(p[5]);
        short pages = Short.parseShort(p[6]);
        long isbn = Long.parseLong(p[7]);
        ItemStatus status = ItemStatus.valueOf(p[8]);
        LocalDate added = LocalDate.parse(p[9]);

        if (p[0].equalsIgnoreCase("TEXTBOOK")) {
            byte grade = Byte.parseByte(p[11]);
            int edition = Integer.parseInt(p[12]);
            boolean answerKey = Boolean.parseBoolean(p[13]);
            return new TextBook(id, p[2], p[3], p[4], year, pages, isbn, status, added, p[10], grade, edition, answerKey);
        }
        return new Book(id, p[2], p[3], p[4], year, pages, isbn, status, added);
    }



    //Üye listesini dosyaya yazar
    public static void saveMembers(List<Member> members) throws IOException {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERS_FILE, StandardCharsets.UTF_8))) {
            writer.write("# ID;AD;SOYAD;TELEFON;TUR;LIMIT;KAYIT_TARIHI;AKTIF");
            writer.newLine();
            for (Member m : members) {
                writer.write(String.join(SEPARATOR, String.valueOf(m.getId()), m.getFirstName(), m.getLastName(),
                        m.getPhone(), String.valueOf(m.getMemberType()), String.valueOf(m.getMaxBooks()),
                        m.getRegistrationDate().toString(), String.valueOf(m.isActive())));
                writer.newLine();
            }
        }
    }


    // BufferedReader + FileReader ile okur
    public static List<Member> loadMembers() throws IOException {
        List<Member> members = new ArrayList<>();
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) {
            return members;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    String[] p = line.split(SEPARATOR);
                    members.add(new Member(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4].charAt(0),
                            Byte.parseByte(p[5]), LocalDate.parse(p[6]), Boolean.parseBoolean(p[7])));
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println(ConsoleColors.warning("members.txt eksik alanlı satır atlandı: " + line));
                } catch (RuntimeException e) {
                    System.out.println(ConsoleColors.warning("members.txt hatalı satır atlandı: " + e.getMessage()));
                }
            }
        }
        return members;
    }


    //Aktif ödünç kayıtlarını dosyaya yazar
    public static void saveLoanLines(List<String> lines) throws IOException {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOANS_FILE, StandardCharsets.UTF_8))) {
            writer.write("# ODUNC_NO;KITAP_ID;UYE_ID;ALIS_TARIHI;SON_TESLIM");
            writer.newLine();
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }


    //Ödünç kayıtlarını Scanner ile okuyup alanlarına ayrılmış biçimde döndürür
    public static List<String[]> loadLoanLines() throws IOException {
        List<String[]> rows = new ArrayList<>();
        File file = new File(LOANS_FILE);
        if (!file.exists()) {
            return rows;
        }
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                rows.add(line.split(SEPARATOR));
            }
        }
        return rows;
    }
}
