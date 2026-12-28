package model;
import exception.InvalidValueException;
import java.time.LocalDate;
import java.util.Locale;

//Kütüphanedeki tüm materyallerimizin ortak üst sınıfı.

public abstract class LibraryItem implements Comparable<LibraryItem> {

    // Kabul edilen en eski basım yılı
    public static final short MIN_YEAR = 1450;

    //Türkçe büyük/küçük harf dönüşümleri için ayar.
    protected static final Locale TR = Locale.forLanguageTag("tr-TR");

    //Otomatik ID üretmek için tüm nesnelerin paylaştığı sayaç.
    private static int idCounter = 1000;

    private final int id; //final olduğu için yapıcıda bir kez veririz,değiştirilmez
    private String title;
    private short publicationYear;
    private ItemStatus status;
    private LocalDate addedDate;

    //Kullanıcıdan yalnızca başlık ve basım yılı bilgilerini alıyoruz.ID, materyalin durumu ve eklenme tarihi otomatik olarak belirleniyor.
    //Burada this doğrudan değişkenlere atama yapmıyor. Atama işlemlerini gerçekleştirecek diğer constructor'ı çağırıyor.
    protected LibraryItem(String title, short publicationYear) {
        this(nextId(), title, publicationYear, ItemStatus.MUSAIT, LocalDate.now());
    }

    //Dosyadan okunan materyaller için tüm alanları alan yapıcımız.
    protected LibraryItem(int id, String title, short publicationYear, ItemStatus status, LocalDate addedDate) {
        if (id <= 0) {
            throw new InvalidValueException("ID pozitif olmalıdır: " + id);
        }
        this.id = id;
        // Dosyadan büyük bir ID okunduysa sayaç ileri alınır, böylece ID çakışması olmaz
        if (id >= idCounter) {
            idCounter = id + 1;
        }
        setTitle(title);
        setPublicationYear(publicationYear);
        setStatus(status);
        setAddedDate(addedDate);
    }

    //bir sonraki benzersiz ID'yi üretir
    private static synchronized int nextId() {
        return idCounter++;
    }
    //bir sonraki verilecek ID değerini döndürür
    public static int getIdCounter() {
        return idCounter;
    }

    public abstract String getItemType();
    public abstract float getDailyFineRate();

    public int getAge() {
        // short publicationYear otomatik olarak int'e genişletilir (implicit dönüşüm)
        return LocalDate.now().getYear() - publicationYear;
    }

    public String getSummary() {
        return "#" + id + " " + formatTitle() + " (" + publicationYear + ")";
    }

   // Başlıktaki her kelimenin ilk harfini Türkçe karakterlere uygun şekilde büyütüyoruz
    protected String formatTitle() {
        String[] words = title.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            sb.append(word.substring(0, 1).toUpperCase(TR))
              .append(word.substring(1))
              .append(' ');
        }
        return sb.toString().trim();
    }


    //ID kimlik bilgisidir ve alt sınıfların bu davranışı değiştirmesi yani override etmesi final ile engellenmiştir.
    public final int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }


    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidValueException("Kitap başlığı boş olamaz.");
        }
        if (title.trim().length() > 100) {
            throw new InvalidValueException("Kitap başlığı en fazla 100 karakter olabilir.");
        }
        this.title = title.trim();
    }

    public short getPublicationYear() {
        return publicationYear;
    }


    //Basım yılı MIN_YEAR ile içinde bulunulan yıl arasında olmalıdır.
    public void setPublicationYear(short publicationYear) {
        int currentYear = LocalDate.now().getYear();
        if (publicationYear < MIN_YEAR || publicationYear > currentYear) {
            throw new InvalidValueException("Basım yılı " + MIN_YEAR + " ile " + currentYear + " arasında olmalıdır.");
        }
        this.publicationYear = publicationYear;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        if (status == null) {
            throw new InvalidValueException("Durum bilgisi boş olamaz.");
        }
        this.status = status;
    }

    public LocalDate getAddedDate() {
        return addedDate;
    }


    public void setAddedDate(LocalDate addedDate) {
        if (addedDate == null) {
            throw new InvalidValueException("Eklenme tarihi boş olamaz.");
        }
        if (addedDate.isAfter(LocalDate.now())) {
            throw new InvalidValueException("Eklenme tarihi gelecekte olamaz.");
        }
        this.addedDate = addedDate;
    }


    //Materyalleri ID numaralarına göre karşılaştırır
    @Override
    public int compareTo(LibraryItem other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (%d) - %s", id, title, publicationYear, status.getLabel());
    }
}
