import java.util.*;

/**
 * Odpalnik całej logiki. W metodzie public static void main dzieje się akcja.
 */
public class Main {
    public static void main(String[] args) {
        // Tworzymy nową instancję mistrzostw i uruchamiamy tę potężną metodę co wszystko mieli.
        Championship championship = new Championship();
        championship.startAnalysis();

        // Wyciągamy w jakim stanie został finał (będzie zapełniony tylko wtedy, gdy ktoś poległ w fazie pucharowej bez przekroczenia 50%)
        PhaseData finalPhase = championship.getFinalPhase();

        // Jeśli odbył się finał:
        if (finalPhase != null) {

            // KROK 19: Robimy sobie oryginalną mapę, żeby dobrać się do Listy państw-gospodarzy z Kroku 18.
            NorthAmericaMap baseMap = new NorthAmericaMap();
            List<String> hosts = baseMap.getHostCountries();

            // Tutaj stworzymy pudełko na przygotowane, posortowane wyniki per państwo.
            Map<String, FanEngagement> hostResults = new HashMap<>();
            for (String host : hosts) {
                // Wywołujemy naszą metodę z varargs (String...) "aggregateEngagements"
                // Podajemy jej w argumencie państwo. Sama je wyfiltruje, i od razu zwróci "w pigułce" zsumowane z niego punkty. Pigułkę wkładamy do mapy.
                hostResults.put(host, finalPhase.aggregateEngagements(host));
            }

            // KROK 20: Tworzenie i test mapy interaktywnej.
            InteractiveMap iMap = new InteractiveMap();
            iMap.highlightCountry("Meksyk"); // Nakazujemy podświetlić
            iMap.generateSvg("interactive.svg"); // Generujemy plik. Meksyk powinien wyjść pomarańczowy w oknie konsoli!

            // KROK 21: Test HeatMapy
            List<NationalTeam> topTwo = finalPhase.getTopTwo();
            Map<NationalTeam, String> colors = new HashMap<>();

            // Standardowy bezpiecznik przed wyrzuceniem błędu do konsoli
            if (topTwo.size() >= 2) {
                // Skoro to finał, mamy dokładnie 2 topowe drużyny w liście pod indeksem 0 i 1. Przypisujemy im unikalne, reprezentatywne kolory (heksy).
                colors.put(topTwo.get(0), "#0055A4"); // Niebieski barwnik
                colors.put(topTwo.get(1), "#009246"); // Zielony barwnik
            }

            // Inicjalizujemy HeatMape, wrzucając przez konstruktor wszystko co przygotowaliśmy.
            HeatMap heatMap = new HeatMap(hostResults, colors);
            // I generujemy wydruk konsolowy - powinniśmy zobaczyć które państwo przybrało barwy Francji, a które Włoch!
            heatMap.generateSvg("heatmap.svg");
        }
    }
}