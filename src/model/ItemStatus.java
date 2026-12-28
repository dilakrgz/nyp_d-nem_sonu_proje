package model;

 //Bir kütüphane materyalinin durumunu ifade eden enum (BONUS:enum kullanımımız)
 //Kitap ya rafta (muasit) ya da bir üyededir (oduncte)

public enum ItemStatus {
    MUSAIT("Müsait"),
    ODUNCTE("Ödünçte");

    private final String label;

    ItemStatus(String label) {
        this.label = label;
    }
    public String getLabel() {
        return label;
    }
}
