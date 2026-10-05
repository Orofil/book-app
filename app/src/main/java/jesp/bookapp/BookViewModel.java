package jesp.bookapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import jesp.bookapp.db.Book;
import jesp.bookapp.db.BookRepository;
import jesp.bookapp.db.BookWithAuthors;

import java.util.List;

public class BookViewModel extends AndroidViewModel {

    private final BookRepository repository;
    private final LiveData<List<BookWithAuthors>> allBooks;

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new BookRepository();
        allBooks = repository.getAllBooks();
    }

    public LiveData<List<BookWithAuthors>> getAllBooks() {
        return allBooks;
    }

    public LiveData<BookWithAuthors> getBook(long bookId) {
        return repository.getBook(bookId);
    }

    public void insertBook(Book book, List<String> authorNames, BookRepository.OnDoneListener listener) {
        repository.insertBook(book, authorNames, listener);
    }

    public void updateBook(Book book, BookRepository.OnDoneListener listener) {
        repository.updateBook(book, listener);
    }

    public void deleteBook(Book book, BookRepository.OnDoneListener listener) {
        repository.deleteBook(book, listener);
    }
}
