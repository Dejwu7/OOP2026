import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Klasa reprezentująca wyniki poparcia dla wszystkich drużyn na konkretnym stadionie.
 */
public class FanEngagement {
    // Miejsce, z którego pochodzą głosy
    private Location location;
    // Mapa: Drużyna -> Liczba oddanych na nią głosów
    private Map<NationalTeam, Long> votes;

    // KROK 11: Leniwe inicjowanie (Lazy Initialization).
    // Domyślnie suma głosów to null (nie policzyliśmy jej jeszcze).
    // Pozwala to oszczędzić procesor – policzymy to tylko wtedy, gdy ktoś faktycznie o to zapyta.
    private Long totalVotes = null;

    // Podstawowy konstruktor
    public FanEngagement(Location location, Map<NationalTeam, Long> votes) {
        this.location = location;
        this.votes = votes;
    }

    // KROK 6: Statyczna metoda fabrykująca. Wzorzec projektowy polegający na tym, 
    // że tworzymy obiekt używając metody, a nie słówka 'new' bezpośrednio w innym kodzie.
    public static FanEngagement parseCsv(String line, Map<String, NationalTeam> teamsMap) {
        // line to np: "MetLife Stadium,New York,USA,450,1131,6465,..."
        // Dzielimy ten tekst po przecinku na tablicę kawałków (stringów)
        String[] parts = line.split(",");

        // Tworzymy lokalizację. parts[2] to państwo, parts[1] miasto, parts[0] stadion
        Location loc = new Location(parts[2], parts[1], parts[0]);

        // Pusta mapa, do której będziemy wrzucać zdekodowane głosy
        Map<NationalTeam, Long> votes = new HashMap<>();

        // Od 3. indeksu w tablicy (czyli de facto 4. kolumny w Excelu) zaczynają się punkty (liczby)
        int colIndex = 3;

        // Przechodzimy po wszystkich wczytanych drużynach (teamsMap z klasy Championship).
        // Bardzo ważne, że zachowaliśmy tam kolejność, inaczej głosy przypisałyby się złym drużynom!
        for (NationalTeam team : teamsMap.values()) {
            if (colIndex < parts.length) {
                // Wyciągamy napis z punktami, ucinamy białe znaki (.trim()), 
                // zamieniamy na liczbę typu Long i wrzucamy do mapy pod odpowiednią drużynę.
                votes.put(team, Long.parseLong(parts[colIndex].trim()));
            }
            colIndex++; // Przechodzimy do następnej liczby w linijce z pliku
        }

        // Zwracamy gotowy, wypchany danymi obiekt
        return new FanEngagement(loc, votes);
    }

    // KROK 9: Metoda zwraca głosy dla podanej drużyny
    public long getVotesFor(NationalTeam team) {
        // getOrDefault chroni przed NullPointerException. Jeśli drużyny nie ma w mapie, zwróci 0.
        return votes.getOrDefault(team, 0L);
    }

    // KROK 9 i 11: Zwraca procentowy udział danej drużyny (od 0.0 do 1.0)
    public double getVoteShare(NationalTeam team) {
        // Leniwa inicjalizacja - liczymy sumę TYLKO ZA PIERWSZYM RAZEM (gdy jest null).
        if (totalVotes == null) {
            // Zamieniamy wartości mapy (liczby) na strumień typu Long i korzystamy z wbudowanego .sum()
            totalVotes = votes.values().stream().mapToLong(Long::longValue).sum();
        }
        // Kolejne wywołania ominą powyższego IFa, bo totalVotes ma już wyliczoną w pamięci wartość!

        // Zapobieganie dzieleniu przez zero
        if (totalVotes == 0) return 0.0;

        // Wynik rzutujemy na double, bo int/int ucięłoby nam wartość po przecinku!
        return (double) getVotesFor(team) / totalVotes;
    }

    // Gettery do odczytywania prywatnych pól
    public Location getLocation() { return location; }
    public Map<NationalTeam, Long> getVotes() { return votes; }

    // KROK 10: Nadpisanie toString(), aby po wpisaniu System.out.println(obiekt) nie pokazywało "krzaczków" z pamięci
    @Override
    public String toString() {
        return votes.keySet().stream() // Bierzemy listę wszystkich drużyn (kluczy z mapy)
                // Sortujemy strumień używając własnego komparatora.
                // Używamy t2 na pierwszym miejscu, a t1 na drugim (t2, t1), co oznacza SORTOWANIE MALEJĄCE (od największych).
                .sorted((t1, t2) -> Double.compare(getVoteShare(t2), getVoteShare(t1)))
                // Mapowanie - każdą drużynę w strumieniu zamieniamy na gotowy tekst używając String.format
                // %s oznacza miejsce na tekst (nazwa drużyny), a %.2f%% oznacza miejsce na liczbę z dwoma miejscami po przecinku i znak procenta.
                .map(team -> String.format("%s: %.2f%%", team.getName(), getVoteShare(team) * 100))
                // Sklejamy wszystkie wygenerowane wyżej linijki w jeden duży tekst, rozdzielając je znakiem nowej linii (\n)
                .collect(Collectors.joining("\n"));
    }
}