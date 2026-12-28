package model;

import exception.InvalidValueException;

import java.time.LocalDate;

/*
 Okul/üniversite ders kitabı bölümümüz kalıtım zincirinin 3. seviyesidir yani LibraryItem-Book-TextBook
 Ders kitapları daha çok talep gördüğü için ödünç süresi daha kısa,gecikme cezası daha yüksektir
 */
public class TextBook extends Book {

    //Ders kitapları için ödünç süresi (gün)
    public static final int TEXTBOOK_LOAN_DAYS = 7;
    //En yüksek sınıf düzeyi(12=lise son sınıf)
    public static final byte MAX_GRADE = 12;

    private String subject;
    private byte gradeLevel;
    private int edition;
    private boolean hasAnswerKey;

    //yayınevi,sayfa sayısı ve baskı bilgisi varsayılan alınır
    public TextBook(String title, String author, short publicationYear, String subject, byte gradeLevel) {
        this(title, author, "MEB Yayınları", publicationYear, DEFAULT_PAGE_COUNT, 0L, subject, gradeLevel, 1, false);
    }


    //Burada üst sınıfın yapıcısı super ile çağrılır.
    public TextBook(String title, String author, String publisher, short publicationYear, short pageCount, long isbn,
                    String subject, byte gradeLevel, int edition, boolean hasAnswerKey) {
        super(title, author, publisher, publicationYear, pageCount, isbn);
        setSubject(subject);
        setGradeLevel(gradeLevel);
        setEdition(edition);
        setHasAnswerKey(hasAnswerKey);
    }


    //Dosyadan okunan kayıtlar için yapıcı
    public TextBook(int id, String title, String author, String publisher, short publicationYear, short pageCount,
                    long isbn, ItemStatus status, LocalDate addedDate, String subject, byte gradeLevel,
                    int edition, boolean hasAnswerKey) {
        super(id, title, author, publisher, publicationYear, pageCount, isbn, status, addedDate);
        setSubject(subject);
        setGradeLevel(gradeLevel);
        setEdition(edition);
        setHasAnswerKey(hasAnswerKey);
    }

    @Override
    public String getItemType() {
        return "Ders Kitabı";
    }

    @Override
    public float getDailyFineRate() {
        return 2.5f;
    }

    @Override
    public int getLoanPeriodDays() {
        return TEXTBOOK_LOAN_DAYS;
    }

    // Üst sınıftaki arama özelliğini ders adına göre arama yaparak genişletiriz
    @Override
    public boolean matchesKeyword(String keyword) {
        return super.matchesKeyword(keyword)
                || (keyword != null && subject.toLowerCase(TR).contains(keyword.trim().toLowerCase(TR)));
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " [" + subject + ", " + gradeLevel + ". sınıf]";
    }


    public String getSubject() {
        return subject;
    }


    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new InvalidValueException("Ders adı boş olamaz.");
        }
        this.subject = subject.trim();
    }

    public byte getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(byte gradeLevel) {
        if (gradeLevel < 1 || gradeLevel > MAX_GRADE) {
            throw new InvalidValueException("Sınıf düzeyi 1 ile " + MAX_GRADE + " arasında olmalıdır.");
        }
        this.gradeLevel = gradeLevel;
    }

    public int getEdition() {
        return edition;
    }


    public void setEdition(int edition) {
        if (edition < 1 || edition > 50) {
            throw new InvalidValueException("Baskı numarası 1 ile 50 arasında olmalıdır.");
        }
        this.edition = edition;
    }

    public boolean isHasAnswerKey() {
        return hasAnswerKey;
    }

    public void setHasAnswerKey(boolean hasAnswerKey) {
        this.hasAnswerKey = hasAnswerKey;
    }


    @Override
    public String toString() {
        return super.toString() + " | " + subject + " - " + gradeLevel + ". sınıf, " + edition + ". baskı"
                + (hasAnswerKey ? ", cevap anahtarlı" : "");
    }
}
