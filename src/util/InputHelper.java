package util;

import java.util.InputMismatchException;
import java.util.Scanner;


 //Klavyeden güvenli veri okumayı sağlayan yardımcı sınıftır
 //Hatalı girişlerde (sayı yerine harf vs) program sonlanmaz kullanıcı uyarılır ve tekrar giriş istenir

public final class InputHelper {

    //Tüm program boyunca tek bir Scanner kullanılır
    private static final Scanner SCANNER = new Scanner(System.in);

    private InputHelper() {
    }


     //Tam sayı okur. Harf girilirse InputMismatchException yakalanır ve tekrar sorulur

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = SCANNER.nextInt();
                SCANNER.nextLine(); // satır sonunu temizle
                return value;
            } catch (InputMismatchException e) {
                SCANNER.nextLine(); // hatalı girdiyi tampondan at
                System.out.println(ConsoleColors.error("Lütfen geçerli bir tam sayı girin!"));
            }
        }
    }


    //readInt overload: belirli bir aralıkta tam sayı okur (do-while döngüsü)

    public static int readInt(String prompt, int min, int max) {
        int value;
        boolean valid;
        do {
            value = readInt(prompt);
            valid = value >= min && value <= max;
            if (!valid) {
                System.out.println(ConsoleColors.error("Değer " + min + " ile " + max + " arasında olmalıdır!"));
            }
        } while (!valid);
        return value;
    }


     //long okur.Long.parseLong hatası NumberFormatException ile yakalanır
    public static long readLong(String prompt) {
        while (true) {
            String text = readString(prompt);
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.error("Lütfen yalnızca rakam girin!"));
            }
        }
    }


    //Boş olmayan bir metin okur.
    public static String readString(String prompt) {
        String text;
        do {
            System.out.print(prompt);
            text = SCANNER.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println(ConsoleColors.error("Bu alan boş bırakılamaz!"));
            }
        } while (text.isEmpty());
        return text;
    }


     //Boş bırakılabilen (isteğe bağlı) bir metin okur
    public static String readOptional(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }


    //İzin verilen karakterlerden birini okur
    public static char readChar(String prompt, String allowed) {
        while (true) {
            String text = readString(prompt).toUpperCase();
            char c = text.charAt(0);
            if (text.length() == 1 && allowed.indexOf(c) >= 0) {
                return c;
            }
            System.out.println(ConsoleColors.error("Geçerli seçenekler: " + allowed));
        }
    }

    public static boolean readYesNo(String prompt) {
        Character answer = readChar(prompt + " (E/H): ", "EH"); // Character wrapper (autoboxing)
        return answer.equals('E');
    }


    public static void waitForEnter() {
        System.out.print(ConsoleColors.info("\nDevam etmek için Enter'a basın..."));
        SCANNER.nextLine();
    }

    public static void close() {
        SCANNER.close();
    }
}
