import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NorthAmericaMap {
    // Prawdziwe ścieżki wektorowe (SVG) rysujące uproszczone kształty państw
    protected Map<String, String> countryPaths = Map.of(
            "USA", "M 50 100 L 250 100 L 250 200 L 50 200 Z",
            "Kanada", "M 50 20 L 250 20 L 250 100 L 50 100 Z",
            "Meksyk", "M 50 200 L 200 200 L 150 280 L 50 250 Z"
    );

    protected String getCountryColor(String countryName) {
        return "#cccccc"; // Domyślny szary kolor
    }

    // Ta metoda TERAZ fizycznie zapisuje plik na dysk
    public void generateSvg(String filename) {
        StringBuilder svg = new StringBuilder();
        // Nagłówek pliku SVG
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 300 300\">\n");

        for (Map.Entry<String, String> entry : countryPaths.entrySet()) {
            String country = entry.getKey();
            String path = entry.getValue();

            // Pobieramy kolor (tutaj zadziała polimorfizm z HeatMap i InteractiveMap!)
            String color = getCountryColor(country);

            // Rysujemy zarys państwa
            svg.append(String.format("  <path d=\"%s\" fill=\"%s\" stroke=\"white\" stroke-width=\"2\" />\n", path, color));

            // Dodajemy podpis (nazwę państwa) na środku
            svg.append(String.format("  <text x=\"%d\" y=\"%d\" font-family=\"Arial\" font-size=\"16\" fill=\"#333\" text-anchor=\"middle\">%s</text>\n",
                    getLabelX(country), getLabelY(country), country));
        }

        svg.append("</svg>");

        // Zapis do pliku
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(svg.toString());
            System.out.println("Utworzono plik na dysku: " + filename);
        } catch (IOException e) {
            System.err.println("Wystąpił błąd podczas zapisu pliku SVG: " + e.getMessage());
        }
    }

    public List<String> getHostCountries() {
        return new ArrayList<>(countryPaths.keySet());
    }

    // --- Pomocnicze metody ustalające, gdzie ma być tekst z nazwą państwa ---
    private int getLabelX(String country) {
        switch (country) {
            case "USA": return 150;
            case "Kanada": return 150;
            case "Meksyk": return 125;
            default: return 0;
        }
    }

    private int getLabelY(String country) {
        switch (country) {
            case "USA": return 155;
            case "Kanada": return 65;
            case "Meksyk": return 245;
            default: return 0;
        }
    }
}