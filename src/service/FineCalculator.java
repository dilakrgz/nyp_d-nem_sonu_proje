package service;

import model.Book;
import model.Member;

// Gecikme cezasını hesaplayan yardımcı sınıftır
// Public olmadığı için yalnızca service paketi içerisinden erişilebilir
// Ceza = gecikme günü * günlük ceza oranı * çarpan olarak hesaplarız
// Çarpan, üye türüne ve gecikme süresine göre iki boyutlu diziden alınır
final class FineCalculator {

    //Gecikme aralıklarının üst sınırları(gün)
    static final int[] DAY_LIMITS = {7, 30};

    static final String[] RANGE_NAMES = {"1-7 gün", "8-30 gün", "30+ gün"};

    // Satır 0:Öğrenci,Satır 1:Standart | Sütunlar:gecikme aralıkları
    static final double[][] FINE_MULTIPLIERS;

    //ceza tablosu sınıf ilk kullanıldığında bir kez hazırlanır
    static {
        FINE_MULTIPLIERS = new double[2][3];
        double[] student = {0.5, 0.75, 1.0};
        double[] standard = {1.0, 1.5, 2.0};
        for (int col = 0; col < student.length; col++) {
            FINE_MULTIPLIERS[0][col] = student[col];
            FINE_MULTIPLIERS[1][col] = standard[col];
        }
    }

    private FineCalculator() {
    }

    /**
     * Gecikme cezasını hesaplar
     * @param book        geciken kitap (Book veya TextBook)
     * @param overdueDays gecikilen gün sayısı
     * @param memberType  üye türü ('O' veya 'S')
     */
    static double calculate(Book book, long overdueDays, char memberType) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        int row = (memberType == Member.STUDENT) ? 0 : 1;
        int col;

        if (overdueDays <= DAY_LIMITS[0]) {
            col = 0;
        } else if (overdueDays <= DAY_LIMITS[1]) {
            col = 1;
        } else {
            col = 2;
        }
        // Gecikme günü, günlük ceza oranı ve çarpan ile toplam cezayı hesaplar
        // Hesaplama sırasında otomatik tür dönüşümü gerçekleşir
        double fine = overdueDays * book.getDailyFineRate() * FINE_MULTIPLIERS[row][col];

        long kurus = (long) (fine * 100.0 + 0.5);
        //Kuruş cinsinden hesaplanan cezayı TL'ye dönüştürür
        return kurus / 100.0;
    }

    //İki boyutlu ceza tablosunu iç içe döngülerle dolaşarak metin haline getirir
    static String describeTable() {
        String[] rowNames = {"Öğrenci", "Standart"};
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("   %-10s", "Üye Türü"));
        for (String range : RANGE_NAMES) {
            sb.append(String.format("%-11s", range));
        }
        sb.append('\n');
        for (int row = 0; row < FINE_MULTIPLIERS.length; row++) {
            sb.append(String.format("   %-10s", rowNames[row]));
            for (int col = 0; col < FINE_MULTIPLIERS[row].length; col++) {
                sb.append(String.format("x%-10.2f", FINE_MULTIPLIERS[row][col]));
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
