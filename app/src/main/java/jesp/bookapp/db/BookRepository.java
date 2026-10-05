package jesp.bookapp.db;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import jesp.bookapp.MainActivity;

import java.util.ArrayList;
import java.util.List;

public class BookRepository {
    private final BookDao bookDao;
    private final AuthorDao authorDao;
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

    public interface OnDoneListener {
        void onDone();
    }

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

    public void updateBook(@NonNull Book book, OnDoneListener listener) {
        MainActivity.db.getTransactionExecutor().execute(() -> {
            bookDao.update(book);
            notifyDone(listener);
        });
    }

    public void deleteBook(@NonNull Book book, OnDoneListener listener) {
        MainActivity.db.getTransactionExecutor().execute(() -> {
            bookDao.delete(book);
            notifyDone(listener);
        });
    }

    private long updateAndReturnID(Book book) {
        bookDao.update(book);
        return book.getID();
    }

    private long getOrCreateAuthorID(String name) {
        Author existing = authorDao.findByName(name);
        if (existing != null) {
            return existing.getID();
        }
        Author author = new Author();
        author.setName(name);
        return authorDao.insert(author);
    }

    private void notifyDone(OnDoneListener listener) {
        if (listener != null) {
            mainThreadHandler.post(listener::onDone);
        }
    }
}
