package jesp.bookapp;

import jesp.bookapp.db.BookWithAuthors;

public class ListItem {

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

    public static ListItem header(String text) {
        return new ListItem(Type.HEADER, text, null);
    }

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
