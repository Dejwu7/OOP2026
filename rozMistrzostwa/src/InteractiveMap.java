/**
 * Krok 20: Dziedziczenie.
 * Słówko extends NorthAmericaMap oznacza, że ta klasa przejmuje WSZYSTKO (metody, własności) z klasy rodzica.
 * Jesteśmy w stanie modyfikować zasady tego, jak rodzic się zachowuje.
 */
public class InteractiveMap extends NorthAmericaMap {

    // Zmienna, w której trzymamy nazwę kraju, w który "kliknęliśmy" myszką (np. Meksyk)
    private String highlightedCountry;

    // Normalny setter - wywoływany gdzieś z programu
    public void highlightCountry(String countryName) {
        this.highlightedCountry = countryName;
    }

    // MAGIA DZIEDZICZENIA.
    // Kiedy wywołamy metodę generateSvg() (której tu nie ma, bo jest w rodzicu!), ta metoda z rodzica
    // natknie się na funkcję getCountryColor. I zamiast użyć swojej szarej z Kroku 18, użyje naszej poniższej!
    @Override
    protected String getCountryColor(String countryName) {
        // equalsIgnoreCase to bezpieczniejsze sprawdzanie (odporne na małe/duże litery typu "meksyk" = "Meksyk")
        if (countryName.equalsIgnoreCase(highlightedCountry)) {
            // Skoro to państwo ma być podświetlone - dajemy mocny pomarańcz
            return "#FF5733";
        }
        // Cała reszta ma wyblakły odcień zlewający się z tłem
        return "#EEEEEE";
    }
}