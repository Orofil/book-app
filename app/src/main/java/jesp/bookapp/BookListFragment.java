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

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.TextView;

import jesp.bookapp.db.BookStatus;
import jesp.bookapp.db.BookWithAuthors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

public class BookListFragment extends Fragment {

    private BookViewModel viewModel;
    private BookAdapter adapter;
    private TextView emptyView;
    private Spinner sortSpinner;
    private MaterialSwitch groupByLocationSwitch;

    private List<BookWithAuthors> listedBooks = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_book_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.rvBookList);
        emptyView = view.findViewById(R.id.tvEmptyList);
        sortSpinner = view.findViewById(R.id.spinnerSort);
        groupByLocationSwitch = view.findViewById(R.id.switch_group_location);
        FloatingActionButton fab = view.findViewById(R.id.fabAddBook);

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

        groupByLocationSwitch.setOnCheckedChangeListener((CompoundButton buttonView, boolean isChecked) -> refreshList());

        // Open book creation
        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), EditBookActivity.class)));

        // Refresh book list when books are changed
        viewModel.getAllBooks().observe(getViewLifecycleOwner(), books -> {
            listedBooks = books == null ? new ArrayList<>() : books;
            refreshList();
        });
    }

    private void refreshList() {
        SortOption sortOption = SortOption.values()[sortSpinner.getSelectedItemPosition()];
        List<BookWithAuthors> sorted = BookListUtils.sorted(listedBooks, sortOption);
        List<ListItem> items = groupByLocationSwitch.isChecked()
                ? BookListUtils.listGroupedByLocation(requireContext(), sorted)
                : BookListUtils.listNoGrouping(sorted);
        adapter.submitList(items);
        emptyView.setVisibility(sorted.isEmpty() ? View.VISIBLE : View.GONE);
    }
}