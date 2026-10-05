package jesp.bookapp.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface AuthorDao {

    @Insert
    long insert(Author author);

    @Query("SELECT * FROM author WHERE name = :name LIMIT 1")
    Author findByName(String name);
}
