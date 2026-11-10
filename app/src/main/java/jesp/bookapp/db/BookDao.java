package jesp.bookapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

/**
 * Data access object for books.
 * <p>
 * Includes inserting, updating, and deleting books, selecting all books or certina books
 * by ID, and inserting and deleting {@link BookAuthor BookAuthors}.
 */
@Dao
public interface BookDao {

    @Insert
    long insert(Book book);

    @Update
    void update(Book book);

    @Delete
    void delete(Book book);

    /** Select all {@link BookWithAuthors} objects. */
    @Transaction
    @Query("SELECT * FROM book")
    LiveData<List<BookWithAuthors>> getAllBooksWithAuthors();

    /** Select the {@link BookWithAuthors} object with the book that has the given ID. */
    @Transaction
    @Query("SELECT * FROM book WHERE ID = :bookID")
    LiveData<BookWithAuthors> getBookWithAuthors(long bookID);

    /** Insert all the given BookAuthors. Ignore conflicts. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertBookAuthors(List<BookAuthor> bookAuthors);

    /** Delete all the {@link BookAuthor BookAuthors} with the book that has the given ID. */
    @Query("DELETE FROM book_author WHERE bookID = :bookID")
    void deleteBookAuthors(long bookID);
}
