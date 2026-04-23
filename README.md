# OOP2026

## Klasy i obiekty

Klasa to przepis a Obiekt to ciastko. Oznacza to, że klasy nie istnieją w pamięci dopiero obiekty są zapisane w pamięci.

Referencja - w Java poprostu nazwa zmiennej (nie dotyczy typów prostych czyli int, float itp.). 
  Przykład:

  *w konstruktorze ustaw referencje na zmienna name*

  `
  public Animal(String name) { <br>
    this.name = name; <br>
  }
  `

Klasa:
  - Struktura kodu:
      atrybuty/pola/zmienne (takie same nazwy dla tego samego)
      konstruktor
      gettery (akcesory) i settery (mutatory)
      metody czyli funkcje w klasie
    
  - nazwy klas piszemy z dużej litery np: Animal
  - nie ma średnika za nawiasem zamykającym ciało klasy (czyli na samym koncu kodu)
    
  - nagłówek (sygnatura):
      specyfikatorDostępu typZwracany nazwaKlasy { ciałoKlasy ... }

Konstruktor:
  - domyślny konstruktor jest zawsze i nie przyjmuje żadnych parametrów (nie musi istnieć jawnie w kodzie)
  - napisanie własnego konstruktora nadpisuje ("niszczy") domyślny konstruktor
  - konstruktory nic nie zwracają
  - nagłówek (sygnatura) konstruktora: public NazwaKlasy() { ... } <- konstruktor domyślny
  - przykład konstruktora:
    
    *mamy klasę Animal z dwoma polami (String) name, (int) age*

    `
    public Animal(String name, int age) {
      this.name = name;
      this.age = age;
    }
    `

  - referencja this oznacza konkretne pole w konkretnym obiekcie

Tworzenie obiektów:
  NazwaKlasy nazwaObiektu = new NazwaKlasy(); <- w nawiasie mamy argumenty
  
