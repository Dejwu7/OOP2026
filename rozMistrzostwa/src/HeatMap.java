import java.util.Map;

/**
 * Krok 21. Kolejne dziedziczenie dla ubarwienia map.
 * Tutaj państwo będzie pomalowane na kolor TEJ reprezentacji, która wygrała w nim najwięcej głosów w finale.
 */
public class HeatMap extends NorthAmericaMap {

    // Słownik z podsumowanymi głosami DLA KAŻDEGO KRAJU (USA->Wyniki, Meksyk->Wyniki itp.)
    private Map<String, FanEngagement> countryResults;
    // Słownik przyporządkowujący kolor koszulek/flagi dla poszczególnej drużyny
    private Map<NationalTeam, String> teamColors;

    // Konstruktor nakazujący wrzucić tu dane z maina (tzw. "wstrzykiwanie zależności")
    public HeatMap(Map<String, FanEngagement> countryResults, Map<NationalTeam, String> teamColors) {
        this.countryResults = countryResults;
        this.teamColors = teamColors;
    }

    @Override
    protected String getCountryColor(String countryName) {
        // Wyciągamy z wyników dany kraj (np. poproś z mapy o rekord dla Meksyku)
        FanEngagement fe = countryResults.get(countryName);

        // Jeśli nie znaleziono rekordów (brak danych o tym kraju) -> 
        // słowo klucz 'super' wzywa metodę getCountryColor na pomoc z oryginalnej klasy NorthAmericaMap (z Kroku 18 - odda szary kolor)
        if (fe == null) return super.getCountryColor(countryName);

        // Kto uzyskał maksimum z danego państwa?
        NationalTeam localWinner = fe.getVotes().entrySet().stream()
                // Funkcja max() wyciąga jeden ostateczny rekord. Używamy domyślnego mechanizmu ComparingByValue, 
                // który przeleci po wartościach punktowych mapy i weźmie największą.
                .max(Map.Entry.comparingByValue())
                // Skoro interesuje nas drużyna(klucz), a nie same cyferki - mapujemy.
                .map(Map.Entry::getKey)
                // Jeśli mapa byłaby pusta, zwróć z bezpiecznika null.
                .orElse(null);

        // Zapytaj o kolor dla wydobytego wyżej zwycięzcy. 
        // Znów, jeśli nie ustawiono mu koloru (np. błąd w Main.java), to wywołaj super.getCountryColor i walnij starym szarym kolorem z rodzica.
        return teamColors.getOrDefault(localWinner, super.getCountryColor(countryName));
    }
}