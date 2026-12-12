# Sorting Madness

Aplikacja umożliwiająca sortowanie zbiorów danych za pomocą różnych algorytmów.

## Technologie

- Java (projekt kompiluje się do wersji 11)
- Maven
- JUnit 5
- Spring Boot

## Budowanie projektu

```bash
mvn clean compile
```

## Sortowanie w terminalu

```bash
mvn compile
java -cp target/classes pl.put.poznan.transformer.app.SortConsole
```

Wybierz typ danych, a następnie numer algorytmu (`1` dla Bubble Sort).
Wpisz wartości oddzielone przecinkami, np. `10, 2, 2, -1` lub `kot, ala, kot`.
Użyj kropki w liczbach dziesiętnych. Naciśnij Enter przy wyborze kierunku, aby sortować rosnąco.
Po wyświetleniu wyniku możesz sortować kolejne dane lub wybrać `0`, aby wyjść.

## Sortowanie przez REST

W katalogu projektu uruchom aplikację Spring Boot:

```bash
mvn spring-boot:run
```

W drugim terminalu pobierz nazwy dostępnych algorytmów:

```bash
curl -fsS http://localhost:8080/sort/algorithms
```

Wybierz Bubble Sort przez parametr `algorithm=bubble-sort`:

```bash
curl -fsS -H 'Content-Type: application/json' \
  -d '[10,2,2,-1]' \
  'http://localhost:8080/sort/numbers?algorithm=bubble-sort&order=ASCENDING'
```

Dla napisów użyj endpointu `/sort/text`:

```bash
curl -fsS -H 'Content-Type: application/json' \
  -d '["kot","ala","kot"]' \
  'http://localhost:8080/sort/text?algorithm=bubble-sort&order=DESCENDING'
```

W odpowiedzi pole `data` zawiera posortowaną listę. Pozostałe pola
to nazwa algorytmu i kierunek. Domyślny kierunek to `ASCENDING`.

Testy uruchomisz poleceniem `mvn test`.
