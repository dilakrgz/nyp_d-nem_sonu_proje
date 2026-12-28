package model;

import exception.InvalidValueException;

import java.util.Locale;
import java.util.Objects;

//Sistemdeki tüm kişilerin ortak üst sınıfı

 //equals() ve hashCode() telefon numarasına göre override edilmiştir ve aynı telefon numarasıyla iki kişi kaydedilemez

public abstract class Person {

    //Türkiye cep telefonu numarası uzunluğu
    public static final int PHONE_LENGTH = 11;

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    //Otomatik kişi numarası üretimi için static sayaç burada üyeler 100'den başlar
    private static int personCounter = 100;

    //Kişi numarası değiştirilemez final alandır
    private final int id;
    private String firstName;
    private String lastName;
    private String phone;

    //Yeni kişi oluşturur numara otomatik verilir
    protected Person(String firstName, String lastName, String phone) {
        this(nextId(), firstName, lastName, phone);
    }


    //Numarası belli olan yani dosyadan okunan kişiler için yapıcmız
    protected Person(int id, String firstName, String lastName, String phone) {
        if (id <= 0) {
            throw new InvalidValueException("Kişi numarası pozitif olmalıdır: " + id);
        }
        this.id = id;
        if (id >= personCounter) {
            personCounter = id + 1;
        }
        setFirstName(firstName);
        setLastName(lastName);
        setPhone(phone);
    }

    private static synchronized int nextId() {
        return personCounter++;
    }


    public static int getPersonCounter() {
        return personCounter;
    }


    public abstract String getRole();

    public abstract int getBorrowLimit();


    public String getFullName() {
        return firstName + " " + lastName.toUpperCase(TR);
    }
    public String getMaskedPhone() {
        return phone.substring(0, 4) + "***" + phone.substring(phone.length() - 4);
    }

    /*
     alt sınıfların ad/soyad/vardiya gibi metin alanlarını doğrulayıp ilk harf büyük biçimine getirmesi için kullanılır.
     Dış sınıfların bu iç kurala ihtiyacı olmadığından public yapılmadı
     */
    protected String normalizeName(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidValueException(fieldName + " boş olamaz.");
        }
        String trimmed = value.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                throw new InvalidValueException(fieldName + " yalnızca harf içermelidir: " + value);
            }
        }
        String[] words = trimmed.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(w.substring(0, 1).toUpperCase(TR)).append(w.substring(1).toLowerCase(TR));
        }
        return sb.toString();
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = normalizeName(firstName, "Ad");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = normalizeName(lastName, "Soyad");
    }

    public String getPhone() {
        return phone;
    }


    public void setPhone(String phone) {
        if (phone == null) {
            throw new InvalidValueException("Telefon numarası boş olamaz.");
        }
        String cleaned = phone.trim().replace(" ", "");
        if (cleaned.length() != PHONE_LENGTH || !cleaned.startsWith("05")) {
            throw new InvalidValueException("Telefon 05 ile başlayan 11 haneli bir numara olmalıdır.");
        }
        for (int i = 0; i < cleaned.length(); i++) {
            if (!Character.isDigit(cleaned.charAt(i))) {
                throw new InvalidValueException("Telefon numarası yalnızca rakam içermelidir.");
            }
        }
        this.phone = cleaned;
    }


    //İki kişinin telefon numaraları aynıysa eşit kabul edilir

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Person)) {
            return false;
        }
        Person other = (Person) obj;
        return phone.equals(other.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phone);
    }

    @Override
    public String toString() {
        return String.format("#%-4d %-24s %-20s %s", id, getFullName(), getRole(), getMaskedPhone());
    }
}
