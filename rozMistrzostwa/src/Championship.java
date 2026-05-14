import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Główna klasa zarządzająca całymi mistrzostwami (dyrektor turnieju).
 */
public class Championship {
    // KROK 2: Używamy LinkedHashMap, a nie zwykłej HashMapy!
    // LinkedHashMap pamięta w jakiej kolejności dodawaliśmy do niej elementy. 
    // To kluczowe, bo w pliku `druzyny.txt` mamy np. Polskę na 7. miejscu, a w CSV na 7. kolumnie są punkty dla Polski.
    // Musimy tę kolejność zachować dla Kroku 6, który idzie po kolumnach od lewej do prawej.
    private Map<String, NationalTeam> teams = new LinkedHashMap<>();

    // Tworzymy pojemnik na fazę grupową od razu...
    private PhaseData groupPhase = new PhaseData();
    // ... a finał na razie to nic (null), stworzymy go tylko jak ktoś zremisuje.
    private PhaseData finalPhase;

    private NationalTeam tournamentWinner;

    // Metoda wymuszająca posortowanie drużyn alfabetycznie przy wyświetlaniu
    public List<NationalTeam> getTeamsAlphabetically() {
        return teams.values().stream()
                // Comparator mówi "Ułóż to rosnąco według litery wyciągniętej za pomocą funkcji getName"
                .sorted(Comparator.comparing(NationalTeam::getName))
                .collect(Collectors.toList());
    }

    // KROK 3: Wczytywanie nazwy z pliku
    public void loadTeams(String filePath) {
        try {
            // Wczytuje cały plik tekstowy. Każda linijka to nowa wartość w Liście
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                // .trim() ucina puste spacje z początku i końca (np. " Polska " zamienia w "Polska")
                String name = line.trim();
                if (!name.isEmpty()) { // Zabezpieczenie przed pustymi linijkami Entera w pliku
                    // Zapisz do słownika. Słowem szukanym jest "Polska", a znaczeniem cała paczka NationalTeam.
                    teams.put(name, new NationalTeam(name));
                }
            }
        } catch (IOException e) {
            System.err.println("Nie znaleziono pliku: " + filePath);
            e.printStackTrace(); // Wyrzuca błąd ścieżki na konsolę (zły folder)
        }
    }

    // Główna logika działania naszego całego kodu na zaliczenie - "Serce aplikacji"
    public void startAnalysis() {
        // Wczytujemy z pliku
        loadTeams("druzyny.txt");
        // Ładujemy punkty. null na trzecim miejscu oznacza: "Wpuść wszystkich z pliku do zabawy, nie blokuj nikogo"
        groupPhase.loadResults("1.csv", teams, null);

        // KROK 13 i 15: Blok Try-Catch
        try {
            // Próbujemy wyłonić zwycięzcę, jeśli w grupie ktoś zebrał >50%
            tournamentWinner = groupPhase.determineLeader();
            System.out.println("Zwycięzca fazy grupowej: " + tournamentWinner.getName());

        } catch (NoClearLeaderException e) { // ZŁAPANO BŁĄD! Czyli z funkcji wrócił nasz wyjątek o braku wyraźnego lidera.

            System.out.println("Brak wyraźnego lidera w fazie grupowej. Przejście do finałów...");

            // Bierzemy dwoje najlepszych (np. Francja i Włochy)
            List<NationalTeam> topTwo = groupPhase.getTopTwo();

            // Zabezpieczenie: jeśli lista nie jest pusta, zaczynamy zabawę z finałami
            if(!topTwo.isEmpty()) {
                // Konwertujemy zwykłą Listę w Set (Zbiór). Tego wymaga metoda w Kroku 7!
                Set<NationalTeam> allowedFinalists = new HashSet<>(topTwo);

                // Czas stworzyć ten pojemnik, który wcześniej był nullem.
                finalPhase = new PhaseData();
                // Wczytujemy plik numer 2. Wysłanie "allowedFinalists" zablokuje dodawanie głosów z pliku dla drużyn np. dla Brazylii czy USA.
                finalPhase.loadResults("2.csv", teams, allowedFinalists);

                try {
                    // Próbujemy ponownie - teraz ktoś na pewno z 2 drużyn musiał zebrać 50%+1 !
                    tournamentWinner = finalPhase.determineLeader();
                    System.out.println("Zwycięzca turnieju: " + tournamentWinner.getName());
                } catch (NoClearLeaderException ex) {
                    // Ostateczne koło ratunkowe! Jak padł remis idealnie punkt w punkt (po równe 50.0%), bierzemy byle pierwszego.
                    tournamentWinner = finalPhase.getTopTwo().get(0);
                }
            }
        }
    }

    // Prosty getter żeby wyprowadzić wynik do metody Main
    public PhaseData getFinalPhase() {
        return finalPhase;
    }
}