package util;

 //Renkli konsol çıktısı için ANSI renk kodlarını içeren yardımcı sınıf
 //(BONUS:renkli konsol) IntelliJ konsolu ve Windows Terminal ANSI renklerini destekler

public final class ConsoleColors {

    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String BOLD = "\u001B[1m";

    private static final boolean ENABLED;

    // STATIC BLOK: sınıf belleğe ilk yüklendiğinde bir kez çalışır
    static {
        String noColor = System.getenv("NO_COLOR");
        ENABLED = (noColor == null);
    }

    private ConsoleColors() {
    }


    public static String colorize(String text, String color) {
        return ENABLED ? color + text + RESET : text;
    }

    //Yeşil (başarılı işlem) mesaj
    public static String success(String text) {
        return colorize("[OK] " + text, GREEN);
    }

    //Kırmızı (hata) mesaj
    public static String error(String text) {
        return colorize("[HATA] " + text, RED);
    }

    //Sarı (uyarı) mesaj
    public static String warning(String text) {
        return colorize("[UYARI] " + text, YELLOW);
    }

    //Camgöbeği (bilgi) mesaj
    public static String info(String text) {
        return colorize(text, CYAN);
    }
    //Kalın mor başlık
    public static String title(String text) {
        return ENABLED ? BOLD + PURPLE + text + RESET : text;
    }
}
