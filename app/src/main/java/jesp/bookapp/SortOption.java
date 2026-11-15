package jesp.bookapp;

/** How to sort a list of books. */
public enum SortOption {
    /** First sort by author, then for the same author sort by book title. */
    AUTHOR_TITLE,
    TITLE,
    YEAR
}
