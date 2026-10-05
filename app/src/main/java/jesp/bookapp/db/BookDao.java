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

@Dao
public interface BookDao {

    @Insert
    long insert(Book book);

    @Update
    void update(Book book);

    @Delete
    void delete(Book book);

    @Transaction
    @Query("SELECT * FROM book")
    LiveData<List<BookWithAuthors>> getAllBooksWithAuthors();

    @Transaction
    @Query("SELECT * FROM book WHERE ID = :bookID")
    LiveData<BookWithAuthors> getBookWithAuthors(long bookID);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertBookAuthors(List<BookAuthor> bookAuthors);

    @Query("DELETE FROM book_author WHERE bookID = :bookID")
    void deleteBookAuthors(long bookID);
}
