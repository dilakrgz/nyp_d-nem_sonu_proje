package service;

import model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

//Generic katalog sınıfı, kütüphane materyallerini tür güvenli şekilde saklar
//T extends LibraryItem sayesinde yalnızca LibraryItem ve alt sınıflarını kabul eder
//Böylece getId() ve getTitle() gibi ortak metotlar kullanılabilir
public class Catalog<T extends LibraryItem> {

    private final String name;
    private final List<T> items;

    public Catalog(String name) {
        this.name = name;
        this.items = new ArrayList<>();
    }
    //Kataloğa yeni materyal ekler ,aynı ID'li materyal varsa eklemez
    //ekleme başarılıysa true yoksa false döner

    public boolean add(T item) {
        if (item == null || containsId(item.getId())) {
            return false;
        }
        return items.add(item);
    }

    public boolean containsId(int id) {
        return findById(id) != null;
    }


    //ID ile materyal arar eğer bulunan materyal yoksa null döner
    public T findById(int id) {
        for (T item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }


    //Aynı ID'ye sahip mevcut materyalin yerine yenisini koyar sonrasında güncelleme yapıldıysa true doner
    public boolean replace(T newItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == newItem.getId()) {
                items.set(i, newItem);
                return true;
            }
        }
        return false;
    }

    //ID ile materyal siler silme yapıldıysa true doner
    public boolean removeById(int id) {
        T item = findById(id);
        return item != null && items.remove(item);
    }


    //Verilen koşula uyan materyalleri döndürür(lambda+Stream API)
    public List<T> filter(Predicate<? super T> condition) {
        return items.stream().filter(condition).toList();
    }


    //Verilen Comparator'a göre sıralanmış bir kopya döndürür
    public List<T> sortedCopy(java.util.Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(items);
        copy.sort(comparator);
        return copy;
    }


    //Comparable ile tanımlı ID ye göre sıralanmış kopya (Collections.sort)
    public List<T> naturalSortedCopy() {
        List<T> copy = new ArrayList<>(items);
        Collections.sort(copy);
        return copy;
    }

    //Katalogdaki her materyali verilen fonksiyona göre dönüştürür ve sonuçları yeni bir liste olarak döndürür
    public <R> List<R> mapTo(Function<? super T, ? extends R> mapper) {
        List<R> result = new ArrayList<>();
        for (T item : items) {
            result.add(mapper.apply(item));
        }
        return result;
    }

    // Katalogdaki tüm materyallerin bulunduğu listenin bir kopyasını döndürür.
    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public int size() {
        return items.size();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + items.size() + " materyal)";
    }
}
