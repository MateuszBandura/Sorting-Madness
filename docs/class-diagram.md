# Diagram klas UML – Sorting Madness

Diagram przedstawia strukturę klas aplikacji w podziale na pakiety (`app`, `logic`, `rest`) oraz powiązania między nimi, w tym realizację wzorca projektowego **Strategia** (`SortAlgorithm` + `SortService`).

```mermaid
classDiagram
    direction TB

    namespace logic {
        class SortAlgorithm~T~ {
            <<interface>>
            +sort(List~T~ data, Comparator~T~ comparator) void
            +sort(List~T~ data, Comparator~T~ comparator, int stepLimit) void
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class BubbleSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class SelectionSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class InsertionSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class MergeSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class QuickSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class HeapSort~T~ {
            +String NAME$
            +sort(List~T~ data, Comparator~T~ comparator, SortStepCounter steps) void
        }

        class SortStepCounter {
            -int limit
            -int steps
            +SortStepCounter(int limit)
            +hasNext() boolean
            +tryStep() boolean
            +getSteps() int
        }

        class SortOrder {
            <<enumeration>>
            ASCENDING
            DESCENDING
            +applyTo(Comparator~T~ comparator) Comparator~T~
        }

        class SortRequest~T~ {
            -List~String~ algorithms
            -List~T~ data
            -SortOrder order
            -int stepLimit
            +SortRequest(List~String~ algorithms, List~T~ data, SortOrder order)
            +SortRequest(List~String~ algorithms, List~T~ data, SortOrder order, int stepLimit)
            +getAlgorithms() List~String~
            +getData() List~T~
            +getStepLimit() int
            +getOrder() SortOrder
        }

        class SortResult~T~ {
            -String algorithm
            -List~T~ data
            -SortOrder order
            -double timeMillis
            +SortResult(String algorithm, List~T~ data, SortOrder order, double timeMillis)
            +getAlgorithm() String
            +getData() List~T~
            +getOrder() SortOrder
            +getTimeMillis() double
        }

        class AlgorithmRegistry~T~ {
            -Map~String, SortAlgorithm~ algorithms
            +AlgorithmRegistry()
            +standard()$ AlgorithmRegistry~T~
            +register(String name, SortAlgorithm~T~ algorithm) void
            +get(String name) SortAlgorithm~T~
            +getNames() Set~String~
        }

        class SortService~T~ {
            -double NANOS_PER_MILLI$
            -AlgorithmRegistry~T~ registry
            -LongSupplier nanoTime
            +SortService(AlgorithmRegistry~T~ registry)
            +SortService(AlgorithmRegistry~T~ registry, LongSupplier nanoTime)
            +sort(SortRequest~T~ request) List~SortResult~
            +sort(SortRequest~T~ request, Comparator~T~ comparator) List~SortResult~
        }
    }

    namespace rest {
        class SortController {
            -AlgorithmRegistry~BigDecimal~ numberAlgorithms
            -SortService~BigDecimal~ numberSorting
            -SortService~String~ textSorting
            +algorithms() Set~String~
            +sortNumbers(SortRequestBody~BigDecimal~ body) List~SortResult~
            +sortText(SortRequestBody~String~ body) List~SortResult~
            +invalidRequest(IllegalArgumentException exception) ResponseEntity
            +unreadableRequest(HttpMessageNotReadableException exception) ResponseEntity
        }

        class SortRequestBody~T~ {
            -List~T~ data
            -List~String~ algorithms
            -SortOrder order
            -Integer stepLimit
            +getData() List~T~
            +setData(List~T~ data) void
            +getAlgorithms() List~String~
            +setAlgorithms(List~String~ algorithms) void
            +getOrder() SortOrder
            +setOrder(SortOrder order) void
            +getStepLimit() Integer
            +setStepLimit(Integer stepLimit) void
            +toSortRequest() SortRequest~T~
        }
    }

    namespace app {
        class SortConsole {
            -Scanner input
            -AlgorithmRegistry~BigDecimal~ numberAlgorithms
            -AlgorithmRegistry~String~ textAlgorithms
            +main(String[] args)$ void
            -run() void
            -sort(AlgorithmRegistry~T~ registry, Function parseValue) void
            -ask(String prompt) String
        }

        class TextTransformerApplication {
            +main(String[] args)$ void
        }
    }

    SortAlgorithm <|.. BubbleSort
    SortAlgorithm <|.. SelectionSort
    SortAlgorithm <|.. InsertionSort
    SortAlgorithm <|.. MergeSort
    SortAlgorithm <|.. QuickSort
    SortAlgorithm <|.. HeapSort

    SortAlgorithm ..> SortStepCounter : zlicza kroki
    AlgorithmRegistry o-- SortAlgorithm : przechowuje strategie
    SortService --> AlgorithmRegistry : pobiera algorytmy
    SortService ..> SortStepCounter : tworzy licznik
    SortService ..> SortRequest : przyjmuje
    SortService ..> SortResult : zwraca
    SortRequest --> SortOrder : kierunek
    SortResult --> SortOrder : kierunek

    SortController --> SortService : deleguje sortowanie
    SortController --> AlgorithmRegistry : lista algorytmow
    SortController ..> SortRequestBody : odbiera JSON
    SortRequestBody ..> SortRequest : konwertuje
    SortRequestBody --> SortOrder : kierunek

    SortConsole --> AlgorithmRegistry : przechowuje
    SortConsole ..> SortService : uruchamia
    SortConsole ..> SortRequest : tworzy
```

## Najważniejsze elementy architektury

- **Wzorzec Strategia (`SortAlgorithm<T>` + `SortService<T>`):** każdy algorytm implementuje wspólny interfejs `SortAlgorithm`, dzięki czemu `SortService` może uruchamiać je wymiennie i mierzyć ich czas wykonania w jednym miejscu.
- **Rejestr strategii (`AlgorithmRegistry<T>`):** przechowuje mapowanie nazw tekstowych (np. `"quick-sort"`) na instancje algorytmów; metoda wytwórcza `standard()` rejestruje komplet 6 algorytmów.
- **Kontrola kroków (`SortStepCounter`):** współdzielony licznik przekazywany do metod `sort(...)`, umożliwiający przerwanie działania algorytmu po zadanej liczbie kroków.
- **Warstwy prezentacji (`rest` i `app`):** `SortController` (REST API) oraz `SortConsole` (interfejs terminalowy) budują niemutowalny obiekt `SortRequest` i delegują wykonanie do `SortService`.
