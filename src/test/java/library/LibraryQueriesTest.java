package library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import model.Book;
import model.Sms;
import model.Visitor;

class LibraryQueriesTest {

    private static final Book EMMA = new Book("Emma", "Jane Austen", 1815, "1", "John Murray");
    private static final Book DUNE = new Book("Dune", "Frank Herbert", 1965, "2", "Chilton Books");
    private static final Book HOBBIT = new Book("The Hobbit", "J.R.R. Tolkien", 1937, "3", "Allen & Unwin");

    private static final List<Visitor> VISITORS = List.of(
            new Visitor("Anna", "Ivanova", "111", true, List.of(EMMA, DUNE, HOBBIT)),
            new Visitor("Boris", "Petrov", "222", true, List.of(DUNE)),
            new Visitor("Clara", "Sidorova", "333", false, List.of(DUNE, HOBBIT)),
            new Visitor("Denis", "Orlov", "444", true, List.of(EMMA, HOBBIT)));

    @Test
    void uniqueBooksHaveNoRepeats() {
        assertEquals(List.of(EMMA, DUNE, HOBBIT), LibraryQueries.uniqueFavoriteBooks(VISITORS));
    }

    @Test
    void booksAreSortedByYear() {
        assertEquals(List.of(EMMA, HOBBIT, DUNE), LibraryQueries.booksSortedByYear(VISITORS));
    }

    @Test
    void findsAuthor() {
        assertTrue(LibraryQueries.hasBookByAuthor(VISITORS, "Jane Austen"));
        assertFalse(LibraryQueries.hasBookByAuthor(VISITORS, "Leo Tolstoy"));
    }

    @Test
    void maxAndAverage() {
        assertEquals(3, LibraryQueries.maxFavoriteCount(VISITORS));
        assertEquals(2.0, LibraryQueries.averageFavoriteCount(VISITORS), 1e-9);
        assertEquals(0, LibraryQueries.maxFavoriteCount(List.of()));
    }

    @Test
    void smsOnlyForSubscribersGroupedByAverage() {
        Map<String, List<Sms>> sms = LibraryQueries.smsBySubscription(VISITORS);
        assertEquals(List.of(new Sms("111", LibraryQueries.BOOKWORM)), sms.get(LibraryQueries.BOOKWORM));
        assertEquals(List.of(new Sms("222", LibraryQueries.READ_MORE)), sms.get(LibraryQueries.READ_MORE));
        assertEquals(List.of(new Sms("444", LibraryQueries.FINE)), sms.get(LibraryQueries.FINE));
        assertEquals(3, sms.values().stream().mapToInt(List::size).sum());
    }

    @Test
    void parsesJsonWithGson() {
        String json = """
                [{"name": "Anna", "surname": "Ivanova", "phone": "111", "subscribed": true,
                  "favoriteBooks": [{"name": "Emma", "author": "Jane Austen", "publishingYear": 1815,
                                     "isbn": "1", "publisher": "John Murray"}]}]
                """;
        List<Visitor> visitors = LibraryLoader.parse(new StringReader(json));
        assertEquals(1, visitors.size());
        assertEquals("Anna Ivanova", visitors.get(0).fullName());
        assertEquals(EMMA, visitors.get(0).getFavoriteBooks().get(0));
    }

    @Test
    void loadsBundledFile() {
        List<Visitor> visitors = LibraryLoader.fromResource("books.json");
        assertEquals(15, visitors.size());
        assertEquals(20, LibraryQueries.uniqueFavoriteBooks(visitors).size());
    }
}
