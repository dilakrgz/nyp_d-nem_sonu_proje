package util;

import java.util.Collection;
import java.util.List;
import java.util.Map;


 //Koleksiyonlar üzerinde tekrar tekrar kullanılan generic yardımcı metotlar
// Generic metotlar ve wildcard (?) kullanım örnekleri bu sınıftadır

public final class CollectionUtils {

    private CollectionUtils() {
    }

    /**
     generic metot her türden listeyi numaralandırarak yazdırır
      @param <T>   listedeki elemanların türü
      @param list  yazdırılacak liste
      @param empty liste boşsa gösterilecek mesaj
     */
    public static <T> void printNumbered(List<T> list, String empty) {
        if (list == null || list.isEmpty()) {
            System.out.println(ConsoleColors.warning(empty));
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            // % operatörü: satırları sırayla renklendirmek için (çift/tek satır)
            String line = String.format("%3d) %s", i + 1, list.get(i));
            System.out.println(i % 2 == 0 ? line : ConsoleColors.colorize(line, ConsoleColors.BLUE));
        }
    }


    //generic metot doğal sıralamaya göre en büyük elemanı bulur
    public static <T extends Comparable<? super T>> T findMax(Collection<? extends T> items) {
        T max = null;
        for (T item : items) {
            if (max == null || item.compareTo(max) > 0) {
                max = item;
            }
        }
        return max;
    }


    public static int countAll(List<?> list) {
        return list == null ? 0 : list.size();
    }

    public static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) {
            total += n.doubleValue();
        }
        return total;
    }


    //generic metot bir Map'i entrySet() üzerinden dolaşarak yazdırır.

    public static <K, V> void printMap(Map<K, V> map, String keyTitle, String valueTitle) {
        System.out.println(String.format("   %-28s %s", keyTitle, valueTitle));
        for (Map.Entry<K, V> entry : map.entrySet()) {
            System.out.println(String.format("   %-28s %s", entry.getKey(), entry.getValue()));
        }
    }
}
