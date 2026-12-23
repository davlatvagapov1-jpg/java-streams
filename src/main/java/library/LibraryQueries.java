package library;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import model.Book;
import model.Sms;
import model.Visitor;

public final class LibraryQueries {

    public static final String BOOKWORM = "you are a bookworm";
    public static final String READ_MORE = "read more";
    public static final String FINE = "fine";

    private LibraryQueries() {
    }

    public static List<Book> uniqueFavoriteBooks(List<Visitor> visitors) {
        return visitors.stream()
                .flatMap(v -> v.getFavoriteBooks().stream())
                .distinct()
                .toList();
    }

    public static List<Book> booksSortedByYear(List<Visitor> visitors) {
        return uniqueFavoriteBooks(visitors).stream()
                .sorted(Comparator.comparingInt(Book::getPublishingYear).thenComparing(Book::getName))
                .toList();
    }

    public static boolean hasBookByAuthor(List<Visitor> visitors, String author) {
        return visitors.stream()
                .flatMap(v -> v.getFavoriteBooks().stream())
                .anyMatch(b -> Objects.equals(b.getAuthor(), author));
    }

    public static int maxFavoriteCount(List<Visitor> visitors) {
        return visitors.stream()
                .mapToInt(Visitor::favoriteCount)
                .max()
                .orElse(0);
    }

    public static double averageFavoriteCount(List<Visitor> visitors) {
        return visitors.stream()
                .mapToInt(Visitor::favoriteCount)
                .average()
                .orElse(0);
    }

    public static Map<String, List<Sms>> smsBySubscription(List<Visitor> visitors) {
        double average = averageFavoriteCount(visitors);
        return visitors.stream()
                .filter(Visitor::isSubscribed)
                .collect(Collectors.groupingBy(v -> category(v.favoriteCount(), average),
                        Collectors.mapping(v -> new Sms(v.getPhone(), category(v.favoriteCount(), average)),
                                Collectors.toList())));
    }

    static String category(int count, double average) {
        int cmp = Double.compare(count, average);
        if (cmp > 0) {
            return BOOKWORM;
        }
        return cmp < 0 ? READ_MORE : FINE;
    }
}
