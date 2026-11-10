package jesp.bookapp.db;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A joining entity for a book-author relation. */
@Entity(
        tableName = "book_author",
        primaryKeys = {"bookID", "authorID"},
        foreignKeys = {
                @ForeignKey(entity = Book.class, parentColumns = "ID", childColumns = "bookID", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Author.class, parentColumns = "ID", childColumns = "authorID", onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("bookID"), @Index("authorID")}
)
public class BookAuthor {

    private long bookID;
    private long authorID;

    public long getBookID() {
        return bookID;
    }

    public void setBookID(long bookID) {
        this.bookID = bookID;
    }

    public long getAuthorID() {
        return authorID;
    }

    public void setAuthorID(long authorID) {
        this.authorID = authorID;
    }
}
