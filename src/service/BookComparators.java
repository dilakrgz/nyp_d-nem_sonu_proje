package service;

import model.Book;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

//Kitapları farklı ölçütlere göre sıralamak için hazır Comparator'lar
//Kullanıcı sıralama ölçütünü menüden seçer.

public final class BookComparators {
    private static final Collator TR_COLLATOR = Collator.getInstance(Locale.forLanguageTag("tr-TR"));


    //Başlığa göre (A-Z).anonim sınıf ile yazılmış Comparator örneği

    public static final Comparator<Book> BY_TITLE = new Comparator<Book>() {
        @Override
        public int compare(Book first, Book second) {
            return TR_COLLATOR.compare(first.getTitle(), second.getTitle());
        }
    };


    //Basım yılına göre (eskiden yeniye) eğer yıl aynıysa başlığa göre.lambda ile yazıldı
    public static final Comparator<Book> BY_YEAR = (first, second) -> {
        int result = Short.compare(first.getPublicationYear(), second.getPublicationYear());
        return result != 0 ? result : BY_TITLE.compare(first, second);
    };

    //Yazar adına göre (A-Z) Method reference ile yazıldı
    public static final Comparator<Book> BY_AUTHOR = Comparator.comparing(Book::getAuthor, TR_COLLATOR);

    //Sayfa sayısına göre (azdan çoğa)
    public static final Comparator<Book> BY_PAGE_COUNT = Comparator.comparingInt(Book::getPageCount);
    private BookComparators() {
    }
}
