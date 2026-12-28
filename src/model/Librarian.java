package model;

import exception.InvalidValueException;
import util.DateUtils;

import java.time.LocalDate;

/*
  Kütüphane görevlisi Person sınıfının ikinci alt sınıfıdır
  Görevliler sistemde nöbetçi personel olarak gösterilir
 */
public class Librarian extends Person {

    //Görevlilerin ödünç sınırı
    public static final int STAFF_LIMIT = 10;

    private String employeeNo;
    private String shift;
    private LocalDate hireDate;
    private int deskNo;

    /**
     * @param id         personel numarası
     * @param firstName  ad
     * @param lastName   soyad
     * @param phone      telefon
     * @param employeeNo sicil no ("G-" ile başlamalı)
     * @param shift      vardiya ("Sabah" / "Akşam")
     * @param hireDate   işe başlama tarihi
     * @param deskNo     çalıştığı masa numarası
     */
    public Librarian(int id, String firstName, String lastName, String phone, String employeeNo, String shift, LocalDate hireDate, int deskNo) {
        super(id, firstName, lastName, phone);
        setEmployeeNo(employeeNo);
        setShift(shift);
        setHireDate(hireDate);
        setDeskNo(deskNo);
    }

    @Override
    public String getRole() {
        return "Kütüphane Görevlisi";
    }

    @Override
    public int getBorrowLimit() {
        return STAFF_LIMIT;
    }


    public String getEmployeeNo() {
        return employeeNo;
    }


    public void setEmployeeNo(String employeeNo) {
        if (employeeNo == null || !employeeNo.trim().toUpperCase().startsWith("G-")) {
            throw new InvalidValueException("Sicil numarası 'G-' ile başlamalıdır.");
        }
        this.employeeNo = employeeNo.trim().toUpperCase();
    }

    public String getShift() {
        return shift;
    }


    public void setShift(String shift) {
        String normalized = normalizeName(shift, "Vardiya");
        if (!normalized.equalsIgnoreCase("Sabah") && !normalized.equalsIgnoreCase("Akşam")) {
            throw new InvalidValueException("Vardiya 'Sabah' veya 'Akşam' olmalıdır.");
        }
        this.shift = normalized;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        if (hireDate == null) {
            throw new InvalidValueException("İşe başlama tarihi boş olamaz.");
        }
        this.hireDate = hireDate;
    }

    public int getDeskNo() {
        return deskNo;
    }

    public void setDeskNo(int deskNo) {
        if (deskNo < 1 || deskNo > 20) {
            throw new InvalidValueException("Masa numarası 1 ile 20 arasında olmalıdır.");
        }
        this.deskNo = deskNo;
    }

    @Override
    public String toString() {
        return super.toString() + String.format("  Sicil: %s  Vardiya: %s  Masa: %d  Başlangıç: %s",
                employeeNo, shift, deskNo, DateUtils.format(hireDate));
    }
}
