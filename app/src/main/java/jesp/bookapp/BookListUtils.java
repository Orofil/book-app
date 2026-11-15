package jesp.bookapp;

import android.content.Context;

import jesp.bookapp.db.Book;
import jesp.bookapp.db.BookWithAuthors;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Utility functions for listing books.
 */
public class BookListUtils {

    /** Required empty constructor. */
    private BookListUtils() {}

    /**
     * Comparator first comparing the name of the first author of a {@link BookWithAuthors}
     * and then the title.
     */
    private static final Comparator<BookWithAuthors> SORT_AUTHOR_TITLE = Comparator
            .comparing((BookWithAuthors b) -> b.getFirstAuthorName().toLowerCase(Locale.getDefault()))
            .thenComparing(b -> b.book.getTitle().toLowerCase(Locale.getDefault()));

    /**
     * Returns the given list of books sorted according to {@code sortOption}.
     * Defaults to {@link SortOption#AUTHOR_TITLE}.
     */
    public static List<BookWithAuthors> sorted(List<BookWithAuthors> books, SortOption sortOption) {
        List<BookWithAuthors> copy = new ArrayList<>(books);
        switch (sortOption) {
            case TITLE:
                copy.sort(Comparator.comparing(b -> b.book.getTitle().toLowerCase(Locale.getDefault())));
                break;
            case YEAR:
                copy.sort(Comparator
                        .comparing((BookWithAuthors b) -> b.book.getYear() == null ? Integer.MAX_VALUE : b.book.getYear())
                        .thenComparing(SORT_AUTHOR_TITLE));
                break;
            case AUTHOR_TITLE:
            default:
                copy.sort(SORT_AUTHOR_TITLE);
                break;
        }
        return copy;
    }

    /**
     * Returns a list of books matching the given query or all books if the query is empty.
     * See {@link #matches(BookWithAuthors, String)} for the matching rules.
     */
    public static List<BookWithAuthors> matching(List<BookWithAuthors> books, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<BookWithAuthors> result = new ArrayList<>();
        if (normalizedQuery.isEmpty()) {
            result.addAll(books);
            return result;
        }

        for (BookWithAuthors bookWithWriters : books) {
            if (matches(bookWithWriters, normalizedQuery)) {
                result.add(bookWithWriters);
            }
        }
        return result;
    }

    /**
     * Checks if the book matches the given query. Searches for the text in the book title,
     * authors, location, publisher, year, page count and comment.
     */
    private static boolean matches(BookWithAuthors ba, String query) {
        Book book = ba.book;
        return contains(book.getTitle(), query)
                || contains(ba.getAuthorNamesJoined(), query)
                || contains(book.getLocation(), query)
                || contains(book.getPublisher(), query)
                || contains(book.getYear() == null ? null : book.getYear().toString(), query)
                || contains(book.getPageCount() == null ? null : book.getPageCount().toString(), query)
                || contains(book.getComment(), query);
    }

    /** Checks if the {@code field} string contains the {@code query} string. */
    private static boolean contains(String field, String query) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(query);
    }

    /** Returns a list of {@link ListItem ListItems} for the given books, not grouped. */
    public static List<ListItem> listNoGrouping(List<BookWithAuthors> sortedBooks) {
        List<ListItem> result = new ArrayList<>();
        for (BookWithAuthors book : sortedBooks) {
            result.add(ListItem.book(book));
        }
        return result;
    }

    /** Returns a list of {@link ListItem ListItems} for the given books, grouped by location. */
    public static List<ListItem> listGroupedByLocation(Context context, List<BookWithAuthors> sortedBooks) {
        // Create separated lists first
        List<BookWithAuthors> withLocation = new ArrayList<>();
        List<BookWithAuthors> withoutLocation = new ArrayList<>();
        for (BookWithAuthors book : sortedBooks) {
            if (book.book.getLocation() != null && !book.book.getLocation().trim().isEmpty()) {
                withLocation.add(book);
            } else {
                withoutLocation.add(book);
            }
        }
        // And sort locations alphabetically
        withLocation.sort(Comparator.comparing(b -> b.book.getLocation().toLowerCase(Locale.getDefault())));

        // Create full list
        List<ListItem> result = new ArrayList<>();
        String currentLocation = null;
        for (BookWithAuthors book : withLocation) {
            String location = book.book.getLocation();
            if (currentLocation == null || !currentLocation.equalsIgnoreCase(location)) {
                result.add(ListItem.header(location));
                currentLocation = location;
            }
            result.add(ListItem.book(book));
        }
        if (!withoutLocation.isEmpty()) {
            result.add(ListItem.header(context.getString(R.string.group_no_location)));
            for (BookWithAuthors book : withoutLocation) {
                result.add(ListItem.book(book));
            }
        }
        return result;
    }
}
