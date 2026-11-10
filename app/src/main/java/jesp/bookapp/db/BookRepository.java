package jesp.bookapp.db;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import jesp.bookapp.MainActivity;

import java.util.ArrayList;
import java.util.List;

/** Database interface for handling books and authors. */
public class BookRepository {

    private final BookDao bookDao;
    private final AuthorDao authorDao;
    /** Handles transaction listener notifications. */
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    public BookRepository() {
        Database database = MainActivity.db;
        bookDao = database.bookDao();
        authorDao = database.authorDao();
    }

    public LiveData<List<BookWithAuthors>> getAllBooks() {
        return bookDao.getAllBooksWithAuthors();
    }

    public LiveData<BookWithAuthors> getBook(long bookID) {
        return bookDao.getBookWithAuthors(bookID);
    }

    /** Interface for a listener that reacts to a database transaction being finished. */
    public interface OnDoneListener {
        /** Executed when a database transaction is finished. */
        void onDone();
    }

    /**
     * Insert or update the given book and all the authors.
     * Deletes any previous authors the book may have had. Notifies the listener when done.
     */
    public void insertBook(@NonNull Book book, @NonNull List<String> authorNames, OnDoneListener listener) {
        MainActivity.db.getTransactionExecutor().execute(() -> {
            long bookID = book.getID() == 0 ? bookDao.insert(book) : updateAndReturnID(book);

            bookDao.deleteBookAuthors(bookID);

            List<BookAuthor> bookAuthors = new ArrayList<>();
            for (String rawName : authorNames) {
                String name = rawName.trim();
                if (name.isEmpty()) {
                    continue;
                }
                long authorID = getOrCreateAuthorID(name);
                BookAuthor bookAuthor = new BookAuthor();
                bookAuthor.setBookID(bookID);
                bookAuthor.setAuthorID(authorID);
                bookAuthors.add(bookAuthor);
            }
            bookDao.insertBookAuthors(bookAuthors);

            notifyDone(listener);
        });
    }

    /** Update the given book. Notifies the listener when done. */
    public void updateBook(@NonNull Book book, OnDoneListener listener) {
        MainActivity.db.getTransactionExecutor().execute(() -> {
            bookDao.update(book);
            notifyDone(listener);
        });
    }

    /** Delete the given book. Notifies the listener when done. */
    public void deleteBook(@NonNull Book book, OnDoneListener listener) {
        MainActivity.db.getTransactionExecutor().execute(() -> {
            bookDao.delete(book);
            notifyDone(listener);
        });
    }

    /** Updates the book in the database and returns its ID. */
    private long updateAndReturnID(Book book) {
        bookDao.update(book);
        return book.getID();
    }

    /**
     * Gets the ID of an existing author for this name,
     * or creates a new author if it doesn't exist.
     */
    private long getOrCreateAuthorID(String name) {
        Author existing = authorDao.findByName(name);
        if (existing != null) {
            return existing.getID();
        }
        Author author = new Author();
        author.setName(name);
        return authorDao.insert(author);
    }

    /** Post to the {@link OnDoneListener#onDone()} of the listener. */
    private void notifyDone(OnDoneListener listener) {
        if (listener != null) {
            mainThreadHandler.post(listener::onDone);
        }
    }
}
