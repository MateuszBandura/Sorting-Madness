package pl.put.poznan.transformer.app;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

import pl.put.poznan.transformer.logic.AlgorithmRegistry;
import pl.put.poznan.transformer.logic.SortOrder;
import pl.put.poznan.transformer.logic.SortRequest;
import pl.put.poznan.transformer.logic.SortResult;
import pl.put.poznan.transformer.logic.SortService;

final class SortConsole {
    private final Scanner input = new Scanner(System.in);
    private final AlgorithmRegistry<BigDecimal> numberAlgorithms = AlgorithmRegistry.standard();
    private final AlgorithmRegistry<String> textAlgorithms = AlgorithmRegistry.standard();

    public static void main(String[] args) {
        new SortConsole().run();
    }

    private void run() {
        System.out.println("Sorting Madness");
        while (true) {
            try {
                String type = ask("\n1. Liczby | 2. Napisy | 0. Zakończ");
                switch (type) {
                    case "0":
                        return;
                    case "1":
                        sort(numberAlgorithms, BigDecimal::new);
                        break;
                    case "2":
                        sort(textAlgorithms, Function.identity());
                        break;
                    default:
                        System.out.println("Wybierz 1, 2 albo 0.");
                }
            } catch (NumberFormatException exception) {
                System.out.println("Podaj poprawną liczbę.");
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            } catch (NoSuchElementException endOfInput) {
                return;
            }
        }
    }

    private <T extends Comparable<? super T>> void sort(
            AlgorithmRegistry<T> registry, Function<String, T> parseValue) {
        List<String> names = new ArrayList<>(registry.getNames());
        names.sort(Comparator.naturalOrder());
        System.out.println("Algorytmy");
        for (int index = 0; index < names.size(); index++) {
            System.out.printf("%d. %s%n", index + 1, names.get(index));
        }

        List<String> selected = new ArrayList<>();
        for (String number : ask("Wybierz numery algorytmów oddzielone przecinkami, np. 1 albo 1,2").split(",", -1)) {
            int choice = Integer.parseInt(number.strip());
            if (choice < 1 || choice > names.size()) {
                throw new IllegalArgumentException("Nie ma algorytmu o numerze " + choice + ".");
            }
            selected.add(names.get(choice - 1));
        }

        String values = ask("Podaj dane oddzielone przecinkami (użyj kropki dziesiętnej w liczbach)");
        List<T> data = new ArrayList<>();
        if (!values.isEmpty()) {
            for (String value : values.split(",", -1)) {
                data.add(parseValue.apply(value.strip()));
            }
        }

        String direction = ask("Kierunek: 1. Rosnąco (domyślnie) | 2. Malejąco");
        SortOrder order;
        switch (direction) {
            case "":
            case "1":
                order = SortOrder.ASCENDING;
                break;
            case "2":
                order = SortOrder.DESCENDING;
                break;
            default:
                throw new IllegalArgumentException("Wybierz 1 albo 2.");
        }

        String limit = ask("Limit kroków na algorytm (Enter lub liczba ≤ 0 oznacza brak limitu)");
        int stepLimit = limit.isEmpty() ? 0 : Integer.parseInt(limit);
        SortRequest<T> request = new SortRequest<>(selected, data, order, stepLimit);
        SortService<T> sortingService = new SortService<>(registry);
        for (SortResult<T> result : sortingService.sort(request, Comparator.naturalOrder())) {
            System.out.printf("%s (%.3f ms): %s%n", result.getAlgorithm(), result.getTimeMillis(), result.getData());
        }
    }

    private String ask(String prompt) {
        System.out.println(prompt);
        System.out.print("> ");
        System.out.flush();
        return input.nextLine().strip();
    }
}
