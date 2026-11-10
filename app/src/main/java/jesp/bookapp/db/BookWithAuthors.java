package jesp.bookapp.db;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link Book} together with a list of its {@link Author Authors}.
 * <p>
 * Authors are saved through the {@link BookAuthor} class.
 */
public class BookWithAuthors {

    @Embedded
    public Book book;

    @Relation(
            parentColumn = "ID",
            entityColumn = "ID",
            associateBy = @Junction(value = BookAuthor.class, parentColumn = "bookID", entityColumn = "authorID")
    )
    public List<Author> authors = new ArrayList<>();

    // TODO or maybe order the books by order written
    /** Get the name of the author that is first alphabetically. */
    public String getFirstAuthorName() {
        String first = null;
        for (Author author : authors) {
            if (first == null || author.getName().compareToIgnoreCase(first) < 0) {
                first = author.getName();
            }
        }
        return first == null ? "" : first;
    }

    /** Get all the author names joined by commas. */
    public String getAuthorNamesJoined() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < authors.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(authors.get(i).getName());
        }
        return builder.toString();
    }
}
