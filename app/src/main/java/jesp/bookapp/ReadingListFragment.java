package jesp.bookapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import jesp.bookapp.db.BookStatus;
import jesp.bookapp.db.BookWithAuthors;

import java.util.ArrayList;
import java.util.List;

/** Fragment for the reading list part of the app. */
public class ReadingListFragment extends Fragment {

    /** Separated sections for different reading statuses. */
    private static final BookStatus[] SECTIONS = {BookStatus.READING, BookStatus.READ, BookStatus.WISHLIST};

    private BookViewModel viewModel;
    private BookAdapter adapter;
    private TextView emptyView;
    private EditText searchEditText;
    
    private List<BookWithAuthors> listedBooks = new ArrayList<>();

    /** Inflates the fragment layout. */
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_reading_list, container, false);
    }

    /** Loads the component layouts, creates the RecyclerView and BookAdapter for it */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.rvReadingList);
        emptyView = view.findViewById(R.id.tvEmptyList);
        searchEditText = view.findViewById(R.id.editSearch);

        adapter = new BookAdapter(new BookAdapter.BookActionListener() {
            @Override
            public void onBookClick(BookWithAuthors book) {
                Intent intent = new Intent(requireContext(), EditBookActivity.class);
                intent.putExtra(EditBookActivity.EXTRA_BOOK_ID, book.book.getID());
                startActivity(intent);
            }

            @Override
            public void onStatusChange(BookWithAuthors book, BookStatus newStatus) {
                book.book.setStatus(newStatus);
                viewModel.updateBook(book.book, null);
            }

            @Override
            public void onDeleteBook(BookWithAuthors book) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.dialog_delete_title)
                        .setMessage(R.string.dialog_delete_message)
                        .setNegativeButton(R.string.action_cancel, null)
                        .setPositiveButton(R.string.action_delete_confirm,
                                (dialog, which) -> viewModel.deleteBook(book.book, null))
                        .show();
            }
        }, true);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Searching
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Update list when books change
        viewModel.getAllBooks().observe(getViewLifecycleOwner(), books -> {
            listedBooks = books == null ? new ArrayList<>() : books;
            refreshList();
        });
    }

    /** Refreshes the book list using the inputted search. */
    private void refreshList() {
        // Search filter
        String query = searchEditText.getText().toString();
        List<BookWithAuthors> matching = BookListUtils.matching(listedBooks, query);

        List<ListItem> items = buildSections(matching);
        adapter.submitList(items);

        emptyView.setText(items.isEmpty() && !query.trim().isEmpty()
                ? R.string.empty_search_results : R.string.empty_reading_list);
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Builds the status sections for the reading list. */
    private List<ListItem> buildSections(List<BookWithAuthors> books) {
        List<ListItem> result = new ArrayList<>();
        for (BookStatus status : SECTIONS) {
            List<BookWithAuthors> inSection = new ArrayList<>();
            for (BookWithAuthors book : books) {
                if (book.book.getStatus() == status) {
                    inSection.add(book);
                }
            }
            if (inSection.isEmpty()) {
                continue;
            }
            List<BookWithAuthors> sorted = BookListUtils.sorted(inSection, SortOption.AUTHOR_TITLE);
            result.add(ListItem.header(BookAdapter.statusLabel(requireContext(), status)));
            result.addAll(BookListUtils.listNoGrouping(sorted));
        }
        return result;
    }
}
