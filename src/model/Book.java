package model;

import exception.BookNotAvailableException;
import exception.InvalidValueException;

import java.time.LocalDate;

/*
  Kütüphanedeki standart kitap.
  Hem LibraryItem sınıfından kalıtım alır hem de Borrowable ve Searchable arayüzlerini implemente eder (interface'lerle çoklu kalıtım)
 */
public class Book extends LibraryItem implements Borrowable, Searchable {

    // Sayfa sayısı girilmezse kullanılacak varsayılan değer
    public static final short DEFAULT_PAGE_COUNT = 100;
    //Standart kitaplar için ödünç süresi (gün)
    public static final int LOAN_PERIOD_DAYS = 14;
    //Kabul edilen en fazla sayfa sayısı
    public static final short MAX_PAGE_COUNT = 5000;

    private String author;
    private String publisher;
    private short pageCount;
    private long isbn;


     //this ile daha kapsamlı yapıcıyı çağırırız.Yalnızca temel bilgilerle kitap oluşturmanın ötesine geçeriz.

    public Book(String title, String author, short publicationYear) {
        this(title, author, "Bilinmiyor", publicationYear, DEFAULT_PAGE_COUNT, 0L);
    }


     //Kullanıcının menüden yeni kitap eklerken kullandığı yapıcı
    public Book(String title, String author, String publisher, short publicationYear, short pageCount, long isbn) {
        super(title, publicationYear);
        setAuthor(author);
        setPublisher(publisher);
        setPageCount(pageCount);
        setIsbn(isbn);
    }

    //burada yapıcı metodu yeni bir kitap oluşturmak için kullanıyoruz
    public Book(int id, String title, String author, String publisher, short publicationYear, short pageCount,
                long isbn, ItemStatus status, LocalDate addedDate) {
        super(id, title, publicationYear, status, addedDate);
        setAuthor(author);
        setPublisher(publisher);
        setPageCount(pageCount);
        setIsbn(isbn);
    }


    @Override
    public String getItemType() {
        return "Kitap";
    }

    @Override
    public float getDailyFineRate() {
        return 1.5f;
    }


    //synchronized ile aynı anda iki thread aynı kitabı alınmaya çalışılırsa kontrol ve durum değişikliği bölünmeden yapılır
    @Override
    public synchronized void borrow() throws BookNotAvailableException {
        if (!isAvailable()) {
            throw new BookNotAvailableException("'" + getTitle() + "' şu anda ödünçte, verilemez.");
        }
        setStatus(ItemStatus.ODUNCTE);
    }

    @Override
    public synchronized void returnItem() {
        setStatus(ItemStatus.MUSAIT);
    }

    @Override
    public boolean isAvailable() {
        return getStatus() == ItemStatus.MUSAIT;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }


    @Override
    public boolean matchesTitle(String keyword) {
        return keyword != null && getTitle().toLowerCase(TR).contains(keyword.trim().toLowerCase(TR));
    }

    @Override
    public boolean matchesAuthor(String keyword) {
        return keyword != null && author.toLowerCase(TR).contains(keyword.trim().toLowerCase(TR));
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        return matchesTitle(keyword) || matchesAuthor(keyword);
    }


    //Üst sınıfın özetini super.getSummary() ile alıp yazar bilgisiyle genişletir
    @Override
    public String getSummary() {
        return super.getSummary() + " - " + author;
    }


    public String getAuthor() {
        return author;
    }


    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new InvalidValueException("Yazar adı boş olamaz.");
        }
        for (char c : author.toCharArray()) {
            if (Character.isDigit(c)) {
                throw new InvalidValueException("Yazar adı rakam içeremez.");
            }
        }
        this.author = author.trim();
    }

    public String getPublisher() {
        return publisher;
    }


    //Yayınevi boş bırakılırsa "Bilinmiyor" olarak kaydedilir
    public void setPublisher(String publisher) {
        this.publisher = (publisher == null || publisher.isBlank()) ? "Bilinmiyor" : publisher.trim();
    }

    public short getPageCount() {
        return pageCount;
    }


    public void setPageCount(short pageCount) {
        if (pageCount < 1 || pageCount > MAX_PAGE_COUNT) {
            throw new InvalidValueException("Sayfa sayısı 1 ile " + MAX_PAGE_COUNT + " arasında olmalıdır.");
        }
        this.pageCount = pageCount;
    }

    public long getIsbn() {
        return isbn;
    }


    public void setIsbn(long isbn) {
        if (isbn < 0 || (isbn != 0 && String.valueOf(isbn).length() != 13)) {
            throw new InvalidValueException("ISBN 13 haneli olmalıdır (bilinmiyorsa 0 girin).");
        }
        this.isbn = isbn;
    }

    @Override
    public String toString() {
        return String.format("%-12s #%-5d %-32s %-22s %-5d %-8s", getItemType(), getId(), formatTitle(),
                author, getPublicationYear(), getStatus().getLabel());
    }
}
