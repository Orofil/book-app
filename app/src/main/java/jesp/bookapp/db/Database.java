package jesp.bookapp.db;

import androidx.room.RoomDatabase;

// TODO export schema
@androidx.room.Database(entities = {
        Book.class,
        Author.class,
        BookAuthor.class
}, version = 1)
public abstract class Database extends RoomDatabase {

    public abstract BookDao bookDao();
    public abstract AuthorDao authorDao();
}
