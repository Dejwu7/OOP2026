/**
 * Prosta klasa przechowująca dane o lokalizacji (Państwo, Miasto, Stadion).
 * Krok 5 z zadania (zamiast 'record', używamy zwykłej klasy dla maksymalnej kompatybilności).
 */
public class Location {
    private String country; // Państwo
    private String city;    // Miasto
    private String stadium; // Stadion

    // Konstruktor wymusza podanie wszystkich 3 wartości przy tworzeniu obiektu.
    public Location(String country, String city, String stadium) {
        this.country = country;
        this.city = city;
        this.stadium = stadium;
    }

    // Gettery do odczytywania poszczególnych wartości.
    // Zauważ, że celowo nie ma setterów - lokalizacja stadionu się nie zmienia, 
    // więc obiekt jest "niemutowalny" (immutable) po utworzeniu.
    public String country() {
        return country;
    }

    public String city() {
        return city;
    }

    public String stadium() {
        return stadium;
    }
}