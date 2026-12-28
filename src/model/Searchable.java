package model;
 //Katalogda aranabilen materyallerin uyması gereken sözleşme(interface)
 //Arama işlemleri büyük/küçük harf duyarsız yapılır

public interface Searchable {

    //Başlık aranan kelimeyi içeriyorsa true içermiyorsa false döndürür
    boolean matchesTitle(String keyword);

    //Yazar adı aranan kelimeyi içeriyorsa true içermiyorsa false döndürür
    boolean matchesAuthor(String keyword);

    // Başlık, yazar ve varsa diğer alanlarda anahtar kelimeyi arar.
    // Herhangi bir alanda eşleşme varsa true, yoksa false döndürür.
    boolean matchesKeyword(String keyword);
}
