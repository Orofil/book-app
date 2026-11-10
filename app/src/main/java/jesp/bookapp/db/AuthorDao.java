package jesp.bookapp.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

/** Data access object for authors.<p>Includes inserting and finding by name. */
@Dao
public interface AuthorDao {

    @Insert
    long insert(Author author);

    /** Select the author that has the given name. */
    @Query("SELECT * FROM author WHERE name = :name LIMIT 1")
    Author findByName(String name);
}
