package jesp.bookapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import jesp.bookapp.db.BookStatus;
import jesp.bookapp.db.BookWithAuthors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

/** Fragment for the book list part of the app. */
public class BookListFragment extends Fragment {

    private BookViewModel viewModel;
    private BookAdapter adapter;
    private TextView emptyView;
    private EditText searchEditText;
    private Spinner sortSpinner;
    private MaterialSwitch groupByLocationSwitch;

    private List<BookWithAuthors> listedBooks = new ArrayList<>();

    /** Inflates the fragment layout. */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_book_list, container, false);
    }

    /** Loads the component layouts, creates the RecyclerView and BookAdapter for it */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.rvBookList);
        emptyView = view.findViewById(R.id.tvEmptyList);
        searchEditText = view.findViewById(R.id.editSearch);
        sortSpinner = view.findViewById(R.id.spinnerSort);
        groupByLocationSwitch = view.findViewById(R.id.switch_group_location);
        FloatingActionButton fab = view.findViewById(R.id.fabAddBook);

        // Create BookAdapter with callbacks for item actions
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
                        .setPositiveButton(R.string.action_delete_confirm, (dialog, which) -> viewModel.deleteBook(book.book, null))
                        .show();
            }
        }, false);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Provide the data for the sort spinner
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Grouping
        groupByLocationSwitch.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> refreshList());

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

        // Open book creation
        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), EditBookActivity.class)));

        // Refresh book list when books are changed
        viewModel.getAllBooks().observe(getViewLifecycleOwner(), books -> {
            listedBooks = books == null ? new ArrayList<>() : books;
            refreshList();
        });
    }

    /** Refreshes the book list using the selected sorting, grouping, and the inputted search. */
    private void refreshList() {
        // Search filter
        String query = searchEditText.getText().toString();
        List<BookWithAuthors> matching = BookListUtils.matching(listedBooks, query);

        SortOption sortOption = SortOption.values()[sortSpinner.getSelectedItemPosition()];
        List<BookWithAuthors> sorted = BookListUtils.sorted(matching, sortOption);
        List<ListItem> items = groupByLocationSwitch.isChecked()
                ? BookListUtils.listGroupedByLocation(requireContext(), sorted)
                : BookListUtils.listNoGrouping(sorted);
        adapter.submitList(items);

        emptyView.setText(sorted.isEmpty() && !query.trim().isEmpty()
                ? R.string.empty_search_results : R.string.empty_books);
        emptyView.setVisibility(sorted.isEmpty() ? View.VISIBLE : View.GONE);
    }
}