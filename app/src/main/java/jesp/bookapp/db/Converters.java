package jesp.bookapp.db;

import androidx.room.TypeConverter;

/**
 * Methods for the database to convert a string to a BookStatus and vice versa.
 */
public class Converters {

    /** Type converter from string to {@link BookStatus}. */
    @TypeConverter
    public static BookStatus toBookStatus(String value) {
        return value == null ? null : BookStatus.valueOf(value);
    }

    /** Type converter from {@link BookStatus} to string. */
    @TypeConverter
    public static String fromBookStatus(BookStatus status) {
        return status == null ? null : status.name();
    }
}
