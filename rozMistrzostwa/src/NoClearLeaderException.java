/**
 * Własny wyjątek dla Kroku 12.
 * Dziedziczymy po klasie Exception, tworząc tzw. "checked exception", czyli wyjątek,
 * który programista piszący kod JEST ZMUSZONY obsłużyć (złapać w try-catch) albo zgłosić dalej w sygnaturze metody (throws).
 */
public class NoClearLeaderException extends Exception {

    // Konstruktor przyjmuje wiadomość z błędem, np. "Nikt nie zdobył 50%",
    // i przekazuje ją wyżej do głównej klasy Exception (używając super(message)).
    public NoClearLeaderException(String message) {
        super(message);
    }
}