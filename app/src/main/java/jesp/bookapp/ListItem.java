package jesp.bookapp;

import jesp.bookapp.db.BookWithAuthors;

/** A book or a labeled header as an item in a displayed list. */
public class ListItem {

    /** A ListItem can be either a header or a book. */
    public enum Type {
        HEADER,
        BOOK
    }

    private final Type type;
    private final String headerText;
    private final BookWithAuthors book;

    private ListItem(Type type, String headerText, BookWithAuthors book) {
        this.type = type;
        this.headerText = headerText;
        this.book = book;
    }

    /** Creates a ListItem for displaying a header text. */
    public static ListItem header(String text) {
        return new ListItem(Type.HEADER, text, null);
    }

    /** Creates a ListItem for displaying a book. */
    public static ListItem book(BookWithAuthors book) {
        return new ListItem(Type.BOOK, null, book);
    }

    public Type getType() {
        return type;
    }

    public String getHeaderText() {
        return headerText;
    }

    public BookWithAuthors getBook() {
        return book;
    }
}
