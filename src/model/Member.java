package model;

import exception.InvalidValueException;
import util.DateUtils;

import java.time.LocalDate;

/*
 Kütüphaneden kitap ödünç alabilen üyeleri temsil eder
 İki tür üyemiz vardır:Öğrenci ('O') ve Standart ('S')
 */
public class Member extends Person {

    public static final char STUDENT = 'O';
    public static final char STANDARD = 'S';
    //Bir üyeye tanınabilecek en yüksek ödünç sınırı
    public static final byte MAX_LIMIT = 10;

    private char memberType;
    private byte maxBooks;
    private LocalDate registrationDate;
    private boolean active;


    public Member(String firstName, String lastName, String phone, char memberType) {
        super(firstName, lastName, phone);//super kullanarak ortak kişisel bilgileri Person sınıfına gönderiyoruz
        setMemberType(memberType);
        setMaxBooks((byte) (this.memberType == STUDENT ? 3 : 5));// Yeni üyenin türüne göre kitap limitini belirler
        setRegistrationDate(LocalDate.now());
        setActive(true);
        //Kayıt tarihini de atar ve üyeliği aktif olarak başlatır
    }


     //Dosyadan okunan üyeler için tüm alanları alan yapıcı metodumuz
    public Member(int id, String firstName, String lastName, String phone, char memberType, byte maxBooks, LocalDate registrationDate, boolean active) {
        super(id, firstName, lastName, phone);
        setMemberType(memberType);
        setMaxBooks(maxBooks);
        setRegistrationDate(registrationDate);
        setActive(active);
    }

    @Override
    public String getRole() {
        return memberType == STUDENT ? "Öğrenci Üye" : "Standart Üye";
    }


    //Pasif üyeler kitap alamaz
    @Override
    public int getBorrowLimit() {
        return active ? maxBooks:0;
    }

    public char getMemberType() {
        return memberType;
    }


    public void setMemberType(char memberType) {
        char upper = Character.toUpperCase(memberType);
        if (upper != STUDENT && upper != STANDARD) {
            throw new InvalidValueException("Üye türü 'O' (Öğrenci) veya 'S' (Standart) olmalıdır.");
        }
        this.memberType = upper;
    }

    public byte getMaxBooks() {
        return maxBooks;
    }


    public void setMaxBooks(byte maxBooks) {
        if (maxBooks < 1 || maxBooks > MAX_LIMIT) {
            throw new InvalidValueException("Ödünç sınırı 1 ile " + MAX_LIMIT + " arasında olmalıdır.");
        }
        this.maxBooks = maxBooks;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }


    public void setRegistrationDate(LocalDate registrationDate) {
        if (registrationDate == null || registrationDate.isAfter(LocalDate.now())) {
            throw new InvalidValueException("Kayıt tarihi boş ya da gelecekte olamaz.");
        }
        this.registrationDate = registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return super.toString() + String.format("  Limit: %d  Kayıt: %s%s", maxBooks,
                DateUtils.format(registrationDate), active ? "" : "  (PASİF)");
    }
}
