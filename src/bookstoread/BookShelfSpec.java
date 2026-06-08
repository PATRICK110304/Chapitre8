package bookstoread;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class BookShelfSpec {

    private BookShelf shelf;
    private Book effectiveJava;
    private Book codeComplete;
    private Book mythicalManMonth;
    private Book cleanCode;

    @BeforeEach
    void init() {
        shelf = new BookShelf();

        effectiveJava = new Book("Effective Java", "Joshua Bloch",
                LocalDate.of(2008, Month.MAY, 8));

        codeComplete = new Book("Code Complete", "Steve McConnel",
                LocalDate.of(2004, Month.JUNE, 9));

        mythicalManMonth = new Book("The Mythical Man-Month",
                "Frederick Phillips Brooks",
                LocalDate.of(1975, Month.JANUARY, 1));

        cleanCode = new Book("Clean Code",
                "Robert C. Martin",
                LocalDate.of(2008, Month.AUGUST, 1));
    }

    @Test
    void shelfEmptyWhenNoBookAdded() {
        BookShelf shelf = new BookShelf();
        assertTrue(shelf.books().isEmpty());
    }

    @Test
    void bookshelfContainsTwoBooksWhenTwoBooksAdded() {
        shelf.add(codeComplete, effectiveJava);
        assertEquals(2, shelf.books().size());
    }

    @Test
    void emptyBookShelfWhenAddIsCalledWithoutBooks() {
        shelf.add();
        assertTrue(shelf.books().isEmpty());
    }

    @Test
    void booksReturnedFromBookShelfIsImmutableForClient() {
        shelf.add(effectiveJava, codeComplete);

        List<Book> books = shelf.books();

        assertThrows(UnsupportedOperationException.class, () -> {
            books.add(mythicalManMonth);
        });
    }

    @Test
    void bookshelfArrangedByBookTitle() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);

        List<Book> books = shelf.arrange();

        assertEquals(
                Arrays.asList(codeComplete, effectiveJava, mythicalManMonth),
                books
        );
    }

    @Test
    void booksInBookShelfAreInInsertionOrderAfterCallingArrange() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);
        shelf.arrange();

        assertEquals(
                Arrays.asList(effectiveJava, codeComplete, mythicalManMonth),
                shelf.books()
        );
    }

    @Test
    void bookshelfArrangedByUserProvidedCriteria() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth);

        List<Book> books = shelf.arrange(Comparator.<Book>naturalOrder().reversed());

        assertEquals(
                Arrays.asList(mythicalManMonth, effectiveJava, codeComplete),
                books
        );
    }

    @Test
    @DisplayName("books grouped by publication year")
    void groupBooksInsideBookShelfByPublicationYear() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth, cleanCode);

        Map<Year, List<Book>> booksByYear = shelf.groupByPublicationYear();

        assertThat(booksByYear.get(Year.of(2008)))
                .contains(effectiveJava, cleanCode);

        assertThat(booksByYear.get(Year.of(2004)))
                .contains(codeComplete);

        assertThat(booksByYear.get(Year.of(1975)))
                .contains(mythicalManMonth);
    }

    @Test
    @DisplayName("books grouped by author")
    void groupBooksByUserProvidedCriteria() {
        shelf.add(effectiveJava, codeComplete, mythicalManMonth, cleanCode);

        Map<String, List<Book>> booksByAuthor = shelf.groupBy(Book::getAuthor);

        assertThat(booksByAuthor.get("Joshua Bloch"))
                .contains(effectiveJava);

        assertThat(booksByAuthor.get("Steve McConnel"))
                .contains(codeComplete);

        assertThat(booksByAuthor.get("Frederick Phillips Brooks"))
                .contains(mythicalManMonth);

        assertThat(booksByAuthor.get("Robert C. Martin"))
                .contains(cleanCode);
    }
}