package app;

import java.util.List;
import java.util.Map;

import library.LibraryLoader;
import library.LibraryQueries;
import model.Book;
import model.Sms;
import model.Visitor;

public class Main {

    public static void main(String[] args) {
        List<Visitor> visitors = LibraryLoader.fromResource("books.json");

        System.out.println("Задание 1. Посетители библиотеки");
        visitors.stream()
                .map(v -> "  " + v.fullName() + ", " + v.getPhone())
                .forEach(System.out::println);
        System.out.println("Количество посетителей: " + visitors.size());

        System.out.println();
        System.out.println("Задание 2. Книги в избранном без повторений");
        List<Book> unique = LibraryQueries.uniqueFavoriteBooks(visitors);
        unique.stream()
                .map(b -> "  " + b.getName() + " – " + b.getAuthor())
                .forEach(System.out::println);
        System.out.println("Количество книг: " + unique.size());

        System.out.println();
        System.out.println("Задание 3. Книги по году издания");
        LibraryQueries.booksSortedByYear(visitors).stream()
                .map(b -> "  " + b.getPublishingYear() + "  " + b.getName())
                .forEach(System.out::println);

        System.out.println();
        String author = "Jane Austen";
        boolean found = LibraryQueries.hasBookByAuthor(visitors, author);
        System.out.println("Задание 4. Книга автора " + author + " в избранном: " + (found ? "есть" : "нет"));

        System.out.println();
        System.out.println("Задание 5. Максимальное число книг в избранном: "
                + LibraryQueries.maxFavoriteCount(visitors));

        System.out.println();
        System.out.printf("Задание 6. SMS подписчикам (среднее число книг в избранном: %.2f)%n",
                LibraryQueries.averageFavoriteCount(visitors));
        Map<String, List<Sms>> sms = LibraryQueries.smsBySubscription(visitors);
        for (String category : List.of(LibraryQueries.BOOKWORM, LibraryQueries.READ_MORE, LibraryQueries.FINE)) {
            List<Sms> group = sms.getOrDefault(category, List.of());
            System.out.println("  \"" + category + "\" – " + group.size() + " сообщ.");
            group.forEach(s -> System.out.println("    " + s));
        }
    }
}
