package model;

import exception.BookNotAvailableException;

 //Ödünç verilebilen materyallerin uyması gereken sözleşme kısmıdır
 //Book sınıfı bu arayüzü implemente eder TextBook ise Book üzerinden devralır

public interface Borrowable {

    /**
     * Materyali ödünç verir durum ödünçte şeklinde gözükür
     * @throws BookNotAvailableException materyal zaten ödünçteyse
     */
    void borrow() throws BookNotAvailableException;

    //Materyalin iadesini alır durumunu müsait yapar
    void returnItem();

     //materyal şu anda ödünç verilebilir durumdaysa true doner
    boolean isAvailable();

    //materyalin kaç günlüğüne ödünç verildiği (türe göre değişir)
    int getLoanPeriodDays();
}
