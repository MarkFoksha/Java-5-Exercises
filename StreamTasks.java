import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class StreamTasks {

    // Task 1: Return names at odd indices formatted as "1. Ivan, 3. Peter"
    public static String formatOddIndexNames(List<String> names) {
        return IntStream.range(0, names.size())
                .filter(i -> i % 2 == 1)
                .mapToObj(i -> i + ". " + names.get(i))
                .collect(Collectors.joining(", "));
    }

    // Task 2: Return uppercase strings sorted in descending order (Z -> A)
    public static List<String> sortUpperCaseDescending(List<String> strings) {
        return strings.stream()
                .map(String::toUpperCase)
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    // Task 3: Extract all numbers from string array and return them sorted, comma-separated
    public static String extractAndSortNumbers(String[] array) {
        return Arrays.stream(array)
                .flatMap(s -> Arrays.stream(s.split(",")))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    // Task 4: Infinite stream of pseudo-random numbers using Linear Congruential Generator
    public static Stream<Long> linearCongruentialGenerator(long a, long c, long m) {
        return linearCongruentialGenerator(1L, a, c, m);
    }

    public static Stream<Long> linearCongruentialGenerator(long seed, long a, long c, long m) {
        return Stream.iterate(seed, x -> Math.floorMod(a * x + c, m));
    }

    // Task 5: Lazily interleave elements from two streams until either runs out
    public static <T> Stream<T> zip(Stream<T> first, Stream<T> second) {
        Iterator<T> firstIterator = first.iterator();
        Iterator<T> secondIterator = second.iterator();

        Iterator<T> zippedIterator = new Iterator<>() {
            private boolean takeFromFirst = true;
            private T nextSecond = null;
            private boolean hasBufferedSecond = false;

            @Override
            public boolean hasNext() {
                if (hasBufferedSecond) {
                    return true;
                }
                return firstIterator.hasNext() && secondIterator.hasNext();
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                if (takeFromFirst) {
                    T firstElement = firstIterator.next();
                    nextSecond = secondIterator.next();
                    hasBufferedSecond = true;
                    takeFromFirst = false;
                    return firstElement;
                } else {
                    T secondElement = nextSecond;
                    nextSecond = null;
                    hasBufferedSecond = false;
                    takeFromFirst = true;
                    return secondElement;
                }
            }
        };

        Spliterator<T> spliterator = Spliterators.spliteratorUnknownSize(
                zippedIterator,
                Spliterator.ORDERED
        );

        return StreamSupport.stream(spliterator, false)
                .onClose(first::close)
                .onClose(second::close);
    }

    public static void main(String[] args) {
        List<String> names = List.of("Oleh", "Ivan", "Maria", "Peter", "Anna", "Dmytro");

        // Task 1
        System.out.println("=== Task 1 ===");
        System.out.println(formatOddIndexNames(names));

        // Task 2
        System.out.println("\n=== Task 2 ===");
        System.out.println(sortUpperCaseDescending(names));

        // Task 3
        System.out.println("\n=== Task 3 ===");
        String[] numbers = {"1, 2, 0", "4, 5"};
        System.out.println(extractAndSortNumbers(numbers));

        // Task 4
        System.out.println("\n=== Task 4 ===");
        long a = 25214903917L;
        long c = 11L;
        long m = 1L << 48;
        List<Long> randomNumbers = linearCongruentialGenerator(a, c, m)
                .limit(10)
                .toList();
        System.out.println(randomNumbers);

        // Task 5
        System.out.println("\n=== Task 5 ===");
        Stream<String> first = Stream.of("A", "B", "C", "D");
        Stream<String> second = Stream.of("1", "2", "3");
        List<String> zipped = zip(first, second).toList();
        System.out.println(zipped);
    }
}
