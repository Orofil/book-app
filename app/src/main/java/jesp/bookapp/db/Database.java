package jesp.bookapp.db;

import androidx.room.AutoMigration;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

// TODO export schema
@androidx.room.Database(entities = {
        Book.class,
        Author.class,
        BookAuthor.class
}, version = 2)
@TypeConverters(Converters.class)
public abstract class Database extends RoomDatabase {

    public abstract BookDao bookDao();
    public abstract AuthorDao authorDao();
}
