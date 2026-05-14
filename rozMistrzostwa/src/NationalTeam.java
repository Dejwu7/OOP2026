import java.util.Objects;

/**
 * Klasa reprezentująca pojedynczą drużynę narodową.
 * Krok 1 z zadania.
 */
public class NationalTeam {
    // Prywatne pole przechowujące nazwę drużyny, np. "Polska"
    private String name;

    // Konstruktor - służy do tworzenia nowych obiektów tej klasy.
    // Zapis 'this.name = name' oznacza: przypisz wartość z argumentu do pola w tej klasie.
    public NationalTeam(String name) {
        this.name = name;
    }

    // Getter - publiczna metoda pozwalająca odczytać prywatne pole z zewnątrz.
    public String getName() {
        return name;
    }

    // BARDZO WAŻNE: Metoda equals decyduje o tym, kiedy dwa obiekty są uznawane za identyczne.
    // Domyślnie Java uważa dwa obiekty za różne, nawet jeśli mają te same dane, jeśli to dwie różne instancje.
    // Nadpisując to (@Override) mówimy Javie: "Dwie drużyny są takie same, jeśli ich nazwa (name) jest taka sama".
    @Override
    public boolean equals(Object o) {
        // Jeśli to dokładnie ten sam obiekt w pamięci - od razu zwróć true
        if (this == o) return true;
        // Jeśli obiekt o jest nullem albo jest z innej klasy (np. porównujemy drużynę z psem) - zwróć false
        if (o == null || getClass() != o.getClass()) return false;

        // Skoro wiemy, że to na pewno drużyna, rzutujemy obiekt (Object o) na typ NationalTeam
        NationalTeam that = (NationalTeam) o;

        // Porównujemy nazwy obu drużyn
        return Objects.equals(name, that.name);
    }

    // hashCode musi być nadpisany zawsze, gdy nadpisujemy equals.
    // Zwraca liczbowy "odcisk palca" obiektu. Używane przez kolekcje takie jak HashMap i HashSet
    // do szybkiego szukania elementów. Skoro name decyduje o unikalności, to na jego podstawie robimy hash.
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}