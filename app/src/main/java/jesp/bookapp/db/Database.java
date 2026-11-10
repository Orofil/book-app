package jesp.bookapp.db;

import androidx.annotation.NonNull;
import androidx.room.AutoMigration;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/** Database for {@link Book Books}, {@link Author Authors} and {@link BookAuthor BookAuthors}. */
@androidx.room.Database(entities = {
        Book.class,
        Author.class,
        BookAuthor.class
}, version = 3, autoMigrations = {
        @AutoMigration(from = 2, to = 3)
})
@TypeConverters(Converters.class)
public abstract class Database extends RoomDatabase {

    public abstract BookDao bookDao();
    public abstract AuthorDao authorDao();

    /**
     * Migration from database version 2 to 3.
     * <p>
     * Creates the unique index for the author name.
     */
    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_Author_name` ON `Author` (`name`)");
        }
    };
}
