package jesp.bookapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import jesp.bookapp.db.Book;
import jesp.bookapp.db.BookWithAuthors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EditBookActivity extends AppCompatActivity {

    /** Name for the extra item in an Intent that passes the ID of the book to add or edit. */
    public static final String EXTRA_BOOK_ID = "jesp.bookapp.extra.BOOK_ID";
    /** Represents the ID of a book that has no ID. */
    private static final int NO_ID = -1;

    private BookViewModel viewModel;
    private int bookID = NO_ID;
    private boolean formPopulated = false;

    private ImageView imageCover;
    private TextInputEditText editTitle;
    private TextInputEditText editAuthors;
    private TextInputEditText editLocation;
    private TextInputEditText editPublisher;
    private TextInputEditText editYear;
    private TextInputEditText editPages;
    private TextInputEditText editComment;

    private String coverUri;
    private String pendingPictureUri;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    onTakePhotoClicked();
                } else {
                    Toast.makeText(this, R.string.msg_camera_permission_required, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<String> requestStoragePermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, R.string.msg_storage_permission_required, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success != null && success && pendingPictureUri != null) {
                    coverUri = pendingPictureUri;
                    updateCoverPreview();
                }
            });

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) {
                    return;
                }
                String saved = ImageStorageUtil.copyToPictures(this, uri, ImageStorageUtil.newFileName());
                if (saved != null) {
                    coverUri = saved;
                    updateCoverPreview();
                } else {
                    Toast.makeText(this, R.string.msg_storage_permission_required, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_edit);

        Toolbar toolbar = findViewById(R.id.toolbarEditBook);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get book and start editing
        bookID = getIntent().getIntExtra(EXTRA_BOOK_ID, NO_ID);
        boolean isEditing = bookID != NO_ID;
        setTitle(isEditing ? R.string.title_edit_book : R.string.title_add_book);

        bindViews();

        viewModel = new ViewModelProvider(this).get(BookViewModel.class);

        if (isEditing) {
            viewModel.getBook(bookID).observe(this, bookWithAuthors -> {
                if (bookWithAuthors != null && !formPopulated) {
                    populateForm(bookWithAuthors);
                    formPopulated = true;
                }
            });
        }
    }

    /** Find views for editor components and add click listeners. */
    private void bindViews() {
        imageCover = findViewById(R.id.ivBook);
        editTitle = findViewById(R.id.editTitle);
        editAuthors = findViewById(R.id.editAuthors);
        editLocation = findViewById(R.id.editLocation);
        editPublisher = findViewById(R.id.editPublisher);
        editYear = findViewById(R.id.editYear);
        editPages = findViewById(R.id.editPages);
        editComment = findViewById(R.id.editComment);

        findViewById(R.id.btnBookPhotoCamera).setOnClickListener(v -> onTakePhotoClicked());
        findViewById(R.id.btnBookPhotoGallery).setOnClickListener(v -> onPickFromGalleryClicked());

        FloatingActionButton fabSave = findViewById(R.id.fabSave);
        fabSave.setOnClickListener(v -> onSaveClicked());
    }

    private void populateForm(BookWithAuthors bookWithAuthors) {
        Book book = bookWithAuthors.book;
        editTitle.setText(book.getTitle());
        editAuthors.setText(bookWithAuthors.getAuthorNamesJoined());
        editLocation.setText(book.getLocation());
        editPublisher.setText(book.getPublisher());
        editYear.setText(book.getYear() == null ? "" : String.valueOf(book.getYear()));
        editPages.setText(book.getPageCount() == null ? "" : String.valueOf(book.getPageCount()));
        editComment.setText(book.getComment());

        coverUri = book.getPhotoURI();
        updateCoverPreview();
    }

    private void updateCoverPreview() {
        if (coverUri != null) {
            imageCover.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(Uri.parse(coverUri))
                    .centerCrop()
                    .into(imageCover);
        } else {
            imageCover.setVisibility(View.GONE);
            Glide.with(this).clear(imageCover);
            imageCover.setImageDrawable(null);
        }
    }

    private void onPickFromGalleryClicked() {
        pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void onTakePhotoClicked() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P // TODO is this needed
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            return;
        }
        launchCamera();
    }

    private void launchCamera() {
        ImageStorageUtil.Destination destination = ImageStorageUtil.createImageDestination(this, ImageStorageUtil.newFileName());
        if (destination.writeUri == null) {
            Toast.makeText(this, R.string.msg_storage_permission_required, Toast.LENGTH_LONG).show();
            return;
        }
        pendingPictureUri = destination.displayUriString;
        takePictureLauncher.launch(destination.writeUri);
    }

    private void onSaveClicked() {
        String title = textOf(editTitle);
        if (TextUtils.isEmpty(title)) {
            editTitle.setError(getString(R.string.error_title_required));
            return;
        }

        Book book = new Book();
        book.setID(bookID == NO_ID ? 0 : bookID);
        book.setTitle(title);
        book.setLocation(textOf(editLocation));
        book.setPublisher(textOf(editPublisher));
        book.setYear(parseIntOrNull(textOf(editYear)));
        book.setPageCount(parseIntOrNull(textOf(editPages)));
        book.setComment(textOf(editComment));
        book.setPhotoURI(coverUri);

        List<String> authorNames = new ArrayList<>(Arrays.asList(textOf(editAuthors).split(",")));

        viewModel.insertBook(book, authorNames, () -> {
            Toast.makeText(this, R.string.msg_book_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void onDeleteClicked() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete_confirm, (dialog, which) -> {
                    Book book = new Book();
                    book.setID(bookID);
                    viewModel.deleteBook(book, () -> {
                        Toast.makeText(this, R.string.msg_book_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    });
                })
                .show();
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static Integer parseIntOrNull(String text) {
        if (TextUtils.isEmpty(text)) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (bookID != NO_ID) {
            getMenuInflater().inflate(R.menu.edit_book_menu, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            finish();
            return true;
        } else if (itemId == R.id.actionDelete) {
            onDeleteClicked();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
