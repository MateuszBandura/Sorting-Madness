# Sorting Madness

Aplikacja służąca do sortowania zbiorów danych różnymi algorytmami. Pomaga ocenić, która metoda
najlepiej sprawdzi się w konkretnym przypadku, i oczywiście porządkuje dane. Liczby są sortowane
według wartości, a teksty leksykograficznie.

Projekt realizujemy w czteroosobowym zespole metodą Scrum w ramach zajęć.
Backlog produktu i sprintów prowadzimy w zakładce
[Issues](https://github.com/MateuszBandura/Sorting-Madness/issues).
Zasady oceny sprintów i Definition of Done opisuje
[arkusz punktowania sprintów](https://docs.google.com/spreadsheets/d/e/2PACX-1vTn6j3M8pmGEzrsQk8mXse7lVHUdhYWkfxbkQiYI23rBtwM4N3bWw0qtupW-gesfCkcYasnZ-eEXl-F/pubhtml).

## Wymagania i stan realizacji

- Co najmniej 6 metod sortowania. Gotowe: Bubble Sort, Selection Sort, Insertion Sort,
  Merge Sort, Quick Sort i Heap Sort.
- Porównanie algorytmów: w jednym żądaniu można wybrać kilka algorytmów, a wynik każdego
  zawiera czas wykonania w milisekundach.
- Sortowanie rosnące i malejące oraz opcjonalny limit kroków, po którym algorytm zwraca
  częściowo posortowane dane.
- Zdalne API (REST, JSON), dzięki któremu aplikację można zintegrować z istniejącymi
  narzędziami. Gotowe.
- Interfejs graficzny (GUI). Planowany w kolejnych sprintach. Do tego czasu interaktywną
  obsługę zapewnia konsola.

## Technologie

- Java (projekt kompiluje się do wersji 11)
- Maven
- JUnit 5
- Spring Boot

## Budowanie projektu

```bash
mvn clean compile
```

Pełny build z testami tworzy wykonywalny plik jar z serwerem REST:

```bash
mvn package
java -jar target/sorting-madness-1.0.0.jar
```

## Dokumentacja kodu

Dokumentacja Javadoc generuje się automatycznie przy każdym budowaniu paczki:

```bash
mvn package
```

Otwórz `target/site/apidocs/index.html`. Dokumentacja z buildów na GitHubie jest dostępna
jako artefakt `javadoc` w zakładce *Actions*.

Diagram klas UML przedstawiający architekturę aplikacji znajduje się w pliku
[docs/class-diagram.md](docs/class-diagram.md).

## Sortowanie w terminalu

```bash
mvn compile
java -cp target/classes pl.put.poznan.transformer.app.SortConsole
```

Wybierz typ danych, a następnie numery algorytmów oddzielone przecinkami (np. `1` albo `1,2`).
Każdy algorytm sortuje własną kopię danych, a wynik pokazuje czas jego wykonania w milisekundach.
Wpisz wartości oddzielone przecinkami, np. `10, 2, 2, -1` lub `kot, ala, kot`.
Użyj kropki w liczbach dziesiętnych. Naciśnij Enter przy wyborze kierunku, aby sortować rosnąco.
Następnie wpisz limit kroków lub naciśnij Enter, żeby sortować do końca.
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

Dane i wszystkie parametry wysyłasz w treści żądania jako JSON:

| Pole | Opis |
|---|---|
| `data` | lista elementów do posortowania (niepusta) |
| `algorithms` | od jednego do wszystkich dostępnych algorytmów, bez powtórzeń |
| `order` | `ASCENDING` (domyślnie) albo `DESCENDING` |
| `stepLimit` | opcjonalny limit kroków każdego algorytmu (patrz [Limit kroków](#limit-kroków)) |

Liczby sortuje endpoint `/sort/numbers`:

```bash
curl -fsS -H 'Content-Type: application/json' \
  -d '{"data": [10, 2, 2, -1], "algorithms": ["bubble-sort", "quick-sort"]}' \
  http://localhost:8080/sort/numbers
```

Napisy sortuje leksykograficznie endpoint `/sort/text`:

```bash
curl -fsS -H 'Content-Type: application/json' \
  -d '{"data": ["kot", "ala", "kot"], "algorithms": ["merge-sort"], "order": "DESCENDING"}' \
  http://localhost:8080/sort/text
```

Odpowiedź to lista z jednym wynikiem na każdy wybrany algorytm, w kolejności z żądania:

```json
[
  {"algorithm":"bubble-sort","data":[-1,2,2,10],"order":"ASCENDING","timeMillis":0.042},
  {"algorithm":"quick-sort","data":[-1,2,2,10],"order":"ASCENDING","timeMillis":0.019}
]
```

`data` to stan listy po zakończeniu obliczeń, a `timeMillis` to czas sortowania w milisekundach, mierzony po
skopiowaniu danych dla danego algorytmu. Domyślny kierunek to `ASCENDING`.
Pusty zbiór danych, brak wyboru, nieznany algorytm, algorytm wybrany dwa razy
oraz treść, która nie jest poprawnym JSON-em, zwracają HTTP 400 z polem `error`.

Testy uruchomisz poleceniem `mvn test`.

## Limit kroków

W konsoli podaj limit po wyborze kierunku. W REST oba endpointy sortowania
przyjmują w treści żądania opcjonalne pole całkowite `stepLimit`. Brak limitu, zero i liczby
ujemne oznaczają pełne sortowanie. Każdy algorytm ma własny licznik i kończy
pracę po osiągnięciu limitu lub po wykonaniu wszystkich kroków.

| Algorytm | Jeden krok |
| --- | --- |
| Bubble Sort | Pełne przejście po nieposortowanej części listy |
| Selection Sort | Wybór kolejnego elementu i ustawienie go na właściwej pozycji |
| Insertion Sort | Wstawienie jednego elementu do posortowanego prefiksu |
| Quick Sort | Pełny podział jednego zakresu na elementy mniejsze, równe i większe względem pivota według komparatora |
| Merge Sort | Pełne scalenie dwóch posortowanych zakresów |
| Heap Sort | Przy budowie kopca jedno wywołanie `heapify` dla węzła wewnętrznego, później przeniesienie korzenia na koniec i naprawa kopca |

Krok liczy się również wtedy, gdy kolejność elementów się nie zmieniła.
Wszystkie wywołania rekurencyjne danego sortowania współdzielą licznik.
Liczba porównań w jednym kroku zależy od algorytmu i danych.

```bash
curl -fsS -H 'Content-Type: application/json' \
  -d '{"data": [4, 1, 3, 2], "algorithms": ["bubble-sort", "merge-sort"], "stepLimit": 1}' \
  http://localhost:8080/sort/numbers
```

Po jednym kroku Bubble Sort zwróci `[1,3,2,4]`, a Merge Sort `[1,4,3,2]`.
