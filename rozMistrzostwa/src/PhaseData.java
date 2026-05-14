import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Klasa reprezentująca zbiór danych dla całej fazy turnieju (zbiera wiele obiektów FanEngagement).
 */
public class PhaseData {
    // Lista przechowująca wyniki z każdego pojedynczego stadionu (pojedynczej linijki w pliku)
    private List<FanEngagement> engagements = new ArrayList<>();

    // KROK 7: Wczytywanie pliku
    // Parametr allowedTeams używamy do finału - żeby zignorować drużyny, które odpadły
    public void loadResults(String filePath, Map<String, NationalTeam> teamsMap, Set<NationalTeam> allowedTeams) {
        try {
            // Wczytuje cały plik do pamięci, zamieniając linijki tekstu na listę (List<String>)
            List<String> lines = Files.readAllLines(Paths.get(filePath));

            // Pętla startuje od 1, a NIE od 0! W ten sposób ignorujemy pierwszą linijkę w pliku CSV (nagłówki kolumn).
            for (int i = 1; i < lines.size(); i++) {
                // Wywołujemy statyczną metodę z Kroku 6 na wczytanej linijce tekstu
                FanEngagement fe = FanEngagement.parseCsv(lines.get(i), teamsMap);

                // (Logika dla finałów) - jeśli przekazano dozwolone drużyny, to robimy czystkę w mapie głosów.
                // retainAll("Zachowaj wszystkie") usunie z mapy punktacji te drużyny, których NIE ma w zbiorze allowedTeams.
                if (allowedTeams != null) {
                    fe.getVotes().keySet().retainAll(allowedTeams);
                }

                // Gotowy obiekt dla jednego stadionu wrzucamy na ogólną listę tej fazy
                engagements.add(fe);
            }
        } catch (IOException e) {
            // Jeśli pliku nie ma na dysku, drukujemy błąd na ekran
            System.err.println("Problem z wczytaniem pliku: " + filePath);
            e.printStackTrace();
        }
    }

    // KROK 8: Agregacja. Metoda zgniata wyniki z kilkudziesięciu stadionów (lista engagements) 
    // w JEDEN wielki, wspólny obiekt z wynikami globalnymi.
    public FanEngagement aggregateEngagements() {
        // Nowa mapa, do której będziemy powoli dosypywać głosy z kolejnych miast
        Map<NationalTeam, Long> aggregatedVotes = new HashMap<>();

        // Lecimy przez wszystkie stadiony zapisane w tej fazie
        for (FanEngagement fe : engagements) {
            // Lecimy przez każdą drużynę z tego konkretnego stadionu
            for (Map.Entry<NationalTeam, Long> entry : fe.getVotes().entrySet()) {
                // Map.merge to super-funkcja! Robi dokładnie to:
                // "Jeśli nie ma jeszcze tej drużyny w aggregatedVotes, to po prostu wstaw wynik."
                // "Ale jeśli ta drużyna już tam jest, weź stary wynik i nowy wynik, a potem zsumuj je (Long::sum)."
                aggregatedVotes.merge(entry.getKey(), entry.getValue(), Long::sum);
            }
        }
        // Zwracamy ten super-obiekt. Lokalizacja jest null, bo zsumowaliśmy np. 100 różnych miast w jedno.
        return new FanEngagement(null, aggregatedVotes);
    }

    // KROK 12: Wyłanianie zwycięzcy
    public NationalTeam determineLeader() throws NoClearLeaderException {
        // Najpierw zsumujmy wszystkie stadiony z tej fazy wywołując metodę nad nami
        FanEngagement total = aggregateEngagements();

        // Pytamy każdą drużynę na liście...
        for (NationalTeam team : total.getVotes().keySet()) {
            // ... czy masz więcej niż połowę wszystkich głosów na świecie?
            if (total.getVoteShare(team) > 0.50) {
                return team; // Jak tak - koniec metody, mamy zwycięzcę!
            }
        }
        // Pętla dobiegła końca, nikt nie miał 50%? Wtedy musimy rzucić wyjątkiem.
        throw new NoClearLeaderException("Brak drużyny z ponad 50% poparciem.");
    }

    // KROK 14: Metoda zwraca dwie drużyny z największą ilością głosów (do awansu)
    public List<NationalTeam> getTopTwo() {
        FanEngagement total = aggregateEngagements();

        return total.getVotes().entrySet().stream()
                // Sortujemy po głosach (getValue). Odwrotność (e2 i e1) by posortować od największego w dół.
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                // Ucina listę tylko do pierwszych 2 wyników
                .limit(2)
                // Wyciągamy z wyników same nazwy (z klucza), ignorując ilość punktów
                .map(Map.Entry::getKey)
                // Zamieniamy strumień na Listę i oddajemy
                .collect(Collectors.toList());
    }

    // KROK 16: Filtr oparty na "varargs" (Zmienna liczba argumentów -> String... )
    // W Jave varargs traktuje się jak zwykłą tablicę (String[]). Ktoś może nam podać 0 słów, 1, 2 albo 3.
    public PhaseData filter(String... locationCriteria) {
        // UWAGA! Tworzymy NOWY obiekt. Dzięki temu nie niszczymy prawdziwych, całkowitych wyników w oryginalnej fazie.
        PhaseData filteredPhase = new PhaseData();

        // Otwieramy strumień na listę wszystkich wczytanych miast i filtrujemy
        filteredPhase.engagements = this.engagements.stream().filter(fe -> {
            Location loc = fe.getLocation();

            // Kaskada sprawdzeń:
            // Jeśli podano >= 1 kryterium i nazwa państwa NIE PASUJE do słowa nr 1 -> odrzucamy ten element (return false)
            if (locationCriteria.length >= 1 && !loc.country().equalsIgnoreCase(locationCriteria[0])) return false;
            // Jeśli podano >= 2 kryteria i miasto NIE PASUJE do słowa nr 2 -> odrzucamy
            if (locationCriteria.length >= 2 && !loc.city().equalsIgnoreCase(locationCriteria[1])) return false;
            // Jeśli podano >= 3 kryteria i stadion NIE PASUJE -> odrzucamy
            if (locationCriteria.length >= 3 && !loc.stadium().equalsIgnoreCase(locationCriteria[2])) return false;

            // Jeśli element przeszedł przez to sito gładko - zostawiamy go (return true)!
            return true;
            // Zebrane po filtrze (prawidłowe) elementy zamieniamy w Listę (collect) i zapisujemy
        }).collect(Collectors.toList());

        return filteredPhase;
    }

    // KROK 17: Statyczny polimorfizm (Przeciążanie metody)
    // Tworzymy metodę O TEJ SAMEJ NAZWIE co w Kroku 8, ale z innym argumentem (String...).
    // Java sama się domyśli której ma użyć na podstawie tego, czy podamy coś w nawiasach czy nie.
    public FanEngagement aggregateEngagements(String... locationCriteria) {
        // Najpierw wywołujemy filtr na naszym obiekcie i otrzymujemy pomniejszoną PhaseData.
        // A potem OD RAZU na tej pomniejszonej paczce, wywołujemy sumowanie i zwracamy ten JEDEN zwinięty obiekt wyników.
        return filter(locationCriteria).aggregateEngagements();
    }
}