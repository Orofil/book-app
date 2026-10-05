package jesp.bookapp;

import android.content.Context;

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

    private static final Comparator<BookWithAuthors> SORT_AUTHOR_TITLE = Comparator
            .comparing((BookWithAuthors b) -> b.getFirstAuthorName().toLowerCase(Locale.getDefault()))
            .thenComparing(b -> b.book.getTitle().toLowerCase(Locale.getDefault()));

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

    public static List<ListItem> listNoGrouping(List<BookWithAuthors> sortedBooks) {
        List<ListItem> result = new ArrayList<>();
        for (BookWithAuthors book : sortedBooks) {
            result.add(ListItem.book(book));
        }
        return result;
    }

    public static List<ListItem> listGroupedByLocation(Context context, List<BookWithAuthors> sortedBooks) {
        List<BookWithAuthors> withLocation = new ArrayList<>();
        List<BookWithAuthors> withoutLocation = new ArrayList<>();
        for (BookWithAuthors book : sortedBooks) {
            if (book.book.getLocation() != null && !book.book.getLocation().trim().isEmpty()) {
                withLocation.add(book);
            } else {
                withoutLocation.add(book);
            }
        }
        withLocation.sort(Comparator.comparing(b -> b.book.getLocation().toLowerCase(Locale.getDefault())));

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
