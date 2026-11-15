package jesp.bookapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import jesp.bookapp.db.Book;
import jesp.bookapp.db.BookRepository;
import jesp.bookapp.db.BookWithAuthors;

import java.util.List;

/**
 * View model for books. Allows for responding to changes in the list of
 * all books and inserting, updating, and deleting books.
 */
public class BookViewModel extends AndroidViewModel {

    private final BookRepository repository;
    private final LiveData<List<BookWithAuthors>> allBooks;

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new BookRepository();
        allBooks = repository.getAllBooks();
    }

    /** Returns an observable list of all {@link BookWithAuthors} objects. */
    public LiveData<List<BookWithAuthors>> getAllBooks() {
        return allBooks;
    }

    /** Returns an observable instance of the {@link BookWithAuthors} with the given ID. */
    public LiveData<BookWithAuthors> getBook(long bookId) {
        return repository.getBook(bookId);
    }

    /** Calls {@link BookRepository#insertBook(Book, List, BookRepository.OnDoneListener)} */
    public void insertBook(Book book, List<String> authorNames, BookRepository.OnDoneListener listener) {
        repository.insertBook(book, authorNames, listener);
    }

    /** Calls {@link BookRepository#updateBook(Book, BookRepository.OnDoneListener)} */
    public void updateBook(Book book, BookRepository.OnDoneListener listener) {
        repository.updateBook(book, listener);
    }

    /** Calls {@link BookRepository#deleteBook(Book, BookRepository.OnDoneListener)} */
    public void deleteBook(Book book, BookRepository.OnDoneListener listener) {
        repository.deleteBook(book, listener);
    }
}
