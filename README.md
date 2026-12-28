# Library Management System | Kütüphane Yönetim Sistemi

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![OOP](https://img.shields.io/badge/OOP-Object%20Oriented-blue)
![Multithreading](https://img.shields.io/badge/Multithreading-Supported-green)
![IDE](https://img.shields.io/badge/IDE-IntelliJ%20IDEA-purple)

## Proje Hakkında

Bu proje, BMT-209 Nesne Yönelimli Programlama dersi kapsamında geliştirilen Java tabanlı bir kütüphane yönetim sistemidir.

Sistem; kitap, üye ve kütüphane görevlilerinin yönetilmesini, kitap ödünç alma ve iade işlemlerinin gerçekleştirilmesini, gecikme cezalarının hesaplanmasını ve verilerin dosyalarda saklanmasını sağlar.

Projenin temel amacı, nesne yönelimli programlama prensiplerini ve Java'nın çeşitli özelliklerini gerçek bir yönetim sistemi üzerinde uygulamaktır.

## Sistem Özellikleri

- Normal kitap ve ders kitabı ekleme
- Kitapları listeleme ve filtreleme
- Başlık, yazar ve ders adına göre arama
- Üye kayıt işlemleri
- Kitap ödünç verme ve iade alma
- Üye türüne göre ödünç alma limiti
- Otomatik gecikme cezası hesaplama
- Farklı kriterlere göre kitap sıralama
- Arka planda geciken kitapların kontrol edilmesi
- Eş zamanlı ödünç alma işlemlerinin simülasyonu
- Dosya tabanlı veri saklama
- Kütüphane istatistiklerinin görüntülenmesi

## Kullanılan Teknolojiler

| Teknoloji | Açıklama |
|---|---|
| Java | Temel programlama dili |
| IntelliJ IDEA | Geliştirme ortamı |
| Java Collections Framework | Koleksiyon yönetimi |
| Java I/O | Dosya okuma ve yazma |
| Java Threads | Çoklu iş parçacığı yönetimi |
| Java Time API | Tarih ve zaman işlemleri |
| Generics | Tür güvenliği |
| UTF-8 | Karakter kodlama |

## Proje Mimarisi

Proje, sorumlulukların birbirinden ayrılması amacıyla paketlere bölünmüştür.

```text
Library-Management-System/
│
├── src/
│   ├── app/
│   │   └── LibraryApp.java
│   │
│   ├── model/
│   │   ├── LibraryItem.java
│   │   ├── Book.java
│   │   ├── TextBook.java
│   │   ├── Person.java
│   │   ├── Member.java
│   │   ├── Librarian.java
│   │   ├── Borrowable.java
│   │   ├── Searchable.java
│   │   └── ItemStatus.java
│   │
│   ├── exception/
│   │   ├── BookNotAvailableException.java
│   │   ├── BookNotFoundException.java
│   │   ├── MemberNotFoundException.java
│   │   ├── InvalidValueException.java
│   │   └── LoanLimitExceededException.java
│   │
│   ├── service/
│   │   ├── Library.java
│   │   ├── Catalog.java
│   │   ├── BookComparators.java
│   │   └── FineCalculator.java
│   │
│   ├── thread/
│   │   ├── OverdueMonitorThread.java
│   │   └── ConcurrentBorrowTask.java
│   │
│   └── util/
│       ├── FileManager.java
│       ├── DateUtils.java
│       ├── InputHelper.java
│       ├── CollectionUtils.java
│       └── ConsoleColors.java
│
├── data/
│   ├── books.txt
│   ├── members.txt
│   └── loans.txt
│
├── .gitignore
└── README.md
```

## Nesne Yönelimli Programlama

| Kavram | Projedeki Kullanımı |
|---|---|
| Encapsulation | Private alanlar, getter ve setter metotları |
| Inheritance | LibraryItem, Book, TextBook, Person, Member, Librarian |
| Abstraction | LibraryItem ve Person soyut sınıfları |
| Polymorphism | Üst sınıf türleri üzerinden farklı nesnelerin yönetilmesi |
| Interface | Borrowable ve Searchable |
| Method Overloading | Farklı parametrelere sahip metotlar |
| Method Overriding | Alt sınıflara özgü metot davranışları |
| Constructor Overloading | Farklı yapıcı metotlar |
| Inner Class | Library içerisindeki Loan sınıfı |
| Enum | ItemStatus |
| Singleton | Library sınıfı |

## Sınıf Hiyerarşisi

```mermaid
classDiagram
    LibraryItem <|-- Book
    Book <|-- TextBook
    Person <|-- Member
    Person <|-- Librarian
    Borrowable <|.. Book
    Searchable <|.. Book

    class LibraryItem {
        <<abstract>>
    }

    class Person {
        <<abstract>>
    }

    class Borrowable {
        <<interface>>
    }

    class Searchable {
        <<interface>>
    }
```

## Ödünç Alma Kuralları

| Materyal Türü | Varsayılan Ödünç Süresi | Günlük Temel Gecikme Cezası |
|---|---:|---:|
| Normal Kitap | 14 gün | 1,50 TL |
| Ders Kitabı | 7 gün | 2,50 TL |

| Kullanıcı Türü | Varsayılan Kitap Limiti |
|---|---:|
| Öğrenci | 3 |
| Standart Üye | 5 |
| Kütüphane Görevlisi | 10 |

Gecikme cezası, gecikme süresi ve üye türüne göre belirlenen çarpan kullanılarak hesaplanır.

## Generics ve Koleksiyonlar

Catalog sınıfında sınırlı tür parametresi kullanılarak yalnızca LibraryItem ve alt sınıflarının kabul edilmesi sağlanmıştır.

Projede kullanılan başlıca yapılar:

- ArrayList
- HashMap
- HashSet
- Generics
- Bounded Type Parameters
- Wildcards
- Comparable
- Comparator
- Lambda Expressions
- Function Interface

## Exception Yönetimi

Sistemde hataların kontrollü biçimde yönetilmesi için özel exception sınıfları oluşturulmuştur.

### Checked Exceptions

- BookNotFoundException
- MemberNotFoundException
- BookNotAvailableException

### Unchecked Exceptions

- InvalidValueException
- LoanLimitExceededException

## Multithreading ve Senkronizasyon

Projede thread oluşturmanın iki farklı yöntemi kullanılmıştır.

### OverdueMonitorThread

Thread sınıfından kalıtım alarak arka planda belirli aralıklarla geciken kitapları kontrol eder.

### ConcurrentBorrowTask

Runnable interface'ini kullanarak eş zamanlı kitap ödünç alma işlemlerini simüle eder.

synchronized metotlar kullanılarak ortak kaynaklar üzerindeki yarış durumlarının önlenmesi amaçlanmıştır.

## Singleton Tasarım Deseni

Library sınıfında Singleton tasarım deseni kullanılmıştır.

Private constructor ve static getInstance() metodu sayesinde sistemdeki kütüphane işlemleri ortak bir Library nesnesi üzerinden yönetilir.

## Dosya İşlemleri

Verilerin program kapatıldıktan sonra da saklanabilmesi için metin dosyaları kullanılmıştır.

- FileWriter
- BufferedWriter
- FileReader
- BufferedReader
- Scanner
- Try-with-resources

Data klasörü mevcut değilse program ilk çalıştırıldığında örnek veriler otomatik olarak oluşturulur.

## Kurulum ve Çalıştırma

### Gereksinimler

- JDK 17 veya üzeri
- IntelliJ IDEA (önerilen)

### IntelliJ IDEA

1. Repository'yi bilgisayarınıza indirin veya klonlayın.
2. IntelliJ IDEA ile proje klasörünü açın.
3. Project SDK olarak uygun JDK sürümünü seçin.
4. Gerekirse src klasörünü Sources Root olarak işaretleyin.
5. src/app/LibraryApp.java dosyasını açın.
6. Main metodunu çalıştırın.

### Windows PowerShell

```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java "-Dfile.encoding=UTF-8" -cp out app.LibraryApp
```

### Linux / macOS

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java "-Dfile.encoding=UTF-8" -cp out app.LibraryApp
```

## Uygulama Menüsü

| No | İşlem |
|---:|---|
| 1 | Kitap ekle |
| 2 | Kitapları listele |
| 3 | Kitap ara |
| 4 | Üye ekle |
| 5 | Kitap ödünç ver |
| 6 | Kitap iade al |
| 7 | Geciken kitapları göster |
| 8 | Kitapları sırala |
| 9 | Verileri dosyaya kaydet |
| 10 | Üyeler, görevliler ve istatistikler |
| 11 | Eş zamanlı ödünç alma testi |
| 0 | Çıkış |
## Uygulama Ekran Görüntüleri

### Ana Menü

![Ana Menü](screenshots/main-menu.png)

### Kitap Listeleme

![Kitap Listeleme](screenshots/book-list.png)

### Kitap Arama

![Kitap Arama](screenshots/book-search.png)

### Geciken Kitaplar ve Ceza Hesaplama

![Geciken Kitaplar](screenshots/overdue-books.png)

### Eş Zamanlı Ödünç Alma Testi

Thread ve synchronized kullanılarak aynı kitabın birden fazla
kişiye eş zamanlı ödünç verilmesi engellenmektedir.

![Thread Testi](screenshots/concurrent-test.png)

### Kütüphane İstatistikleri ve Polymorphism

![İstatistikler](screenshots/statistics.png)

### Yazar İstatistikleri ve İşlem Geçmişi

![İşlem Geçmişi](screenshots/activity-log.png)
## Geliştiriciler

- Dilanur Sinem Karagöz
- Saliha Kaplan

## Akademik Bilgiler

- Ders: BMT-209 Nesne Yönelimli Programlama
- Proje: Dönem Sonu Projesi
- Yıl: 2026
- Şube: 2

Bu proje eğitim amacıyla geliştirilmiştir.