package jesp.bookapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import jesp.bookapp.db.Book;
import jesp.bookapp.db.BookStatus;
import jesp.bookapp.db.BookWithAuthors;

import java.util.ArrayList;
import java.util.List;

/** Handles how books are displayed in RecyclerView lists. */
public class BookAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /** List header item (e.g. "Reading", "Wishlist" separators for the reading list). */
    private static final int VIEW_TYPE_HEADER = 0;
    /** List book item. */
    private static final int VIEW_TYPE_BOOK = 1;

    /** Interface for the for a listener that reacts to events on a book list item. */
    public interface BookActionListener {
        /** Called when a book item is clicked. */
        void onBookClick(BookWithAuthors book);
        /** Called when the status of a book item is changed. */
        void onStatusChange(BookWithAuthors book, BookStatus newStatus);
        /** Called when a book item is deleted. */
        void onDeleteBook(BookWithAuthors book);
    }

    /** Items in the RecyclerView list. */
    private final List<ListItem> items = new ArrayList<>();
    /** Listener for actions done on a book item. */
    private final BookActionListener listener;
    /** If the comment is displayed for this book item. */
    private final boolean showComment;

    /**
     * Create adapter for a RecyclerView, including a listener for actions on a book item
     * and whether to show comments in the book items.
     */
    public BookAdapter(BookActionListener listener, boolean showComment) {
        this.listener = listener;
        this.showComment = showComment;
    }

    /** Submit the list of book items to the adapter. */
    public void submitList(List<ListItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    /** Get integer value of the type of the item at the given position. */
    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType() == ListItem.Type.HEADER ? VIEW_TYPE_HEADER : VIEW_TYPE_BOOK;
    }

    /** Inflate the view for the given viewType. */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.item_header, parent, false));
        }
        return new BookViewHolder(inflater.inflate(R.layout.item_book, parent, false));
    }

    /** Bind the appropriate object from the item at the given position to the respective ViewHolder. */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ListItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item.getHeaderText());
        } else {
            ((BookViewHolder) holder).bind(item.getBook());
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Return the string representation of the given BookStatus. */
    public static String statusLabel(Context context, BookStatus status) {
        switch (status) {
            case READING:
                return context.getString(R.string.status_reading);
            case READ:
                return context.getString(R.string.status_read);
            case WISHLIST:
                return context.getString(R.string.status_wishlist);
            case OWNED:
            default:
                return context.getString(R.string.status_owned);
        }
    }

    /** Return the color associated with the given BookStatus. */
    private static int statusColor(BookStatus status) {
        switch (status) {
            case READING:
                return R.color.status_reading;
            case READ:
                return R.color.status_read;
            case WISHLIST:
                return R.color.status_wishlist;
            case OWNED:
            default:
                return R.color.status_owned;
        }
    }

    /** The ViewHolder for a header item, including its components. */
    private static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView textHeader;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            textHeader = itemView.findViewById(R.id.tvHeader);
        }

        /** Set the TextView of this header item to display the given text. */
        void bind(String text) {
            textHeader.setText(text);
        }
    }

    /** The ViewHolder for a book item, including its components. */
    private class BookViewHolder extends RecyclerView.ViewHolder {
        private final View layout;
        private final ImageView ivBookImage;
        private final TextView textTitle;
        private final TextView textAuthors;
        private final TextView textInfo;
        private final TextView textLocation;
        private final TextView textComment;
        private final ImageButton btnInfo;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.layoutBookItem);
            ivBookImage = itemView.findViewById(R.id.ivBookImage);
            textTitle = itemView.findViewById(R.id.tvBookName);
            textAuthors = itemView.findViewById(R.id.tvBookAuthor);
            textInfo = itemView.findViewById(R.id.tvBookInfo);
            textLocation = itemView.findViewById(R.id.tvBookLocation);
            textComment = itemView.findViewById(R.id.tvBookComment);
            btnInfo = itemView.findViewById(R.id.btnBookInfo);
        }

        /** Set the texts and image of this book item to display the data from the {@code bookWithAuthors}. */
        void bind(BookWithAuthors bookWithAuthors) {
            Context context = itemView.getContext();
            Book book = bookWithAuthors.book;

            textTitle.setText(book.getTitle());

            String authorNames = bookWithAuthors.getAuthorNamesJoined();
            if (authorNames.isEmpty()) {
                textAuthors.setText(R.string.label_unknown_author);
            } else {
                textAuthors.setText(context.getString(R.string.label_by, authorNames));
            }

            StringBuilder meta = new StringBuilder();
            if (book.getYear() != null) {
                meta.append(book.getYear());
            }
            if (book.getPublisher() != null && !book.getPublisher().isEmpty()) {
                if (meta.length() > 0) meta.append(" • ");
                meta.append(book.getPublisher());
            }
            if (book.getPageCount() != null) {
                if (meta.length() > 0) meta.append(" • ");
                meta.append(context.getString(R.string.label_page_count, book.getPageCount()));
            }
            textInfo.setText(meta.toString());
            textInfo.setVisibility(meta.length() > 0 ? View.VISIBLE : View.GONE);

            if (book.getLocation() != null && !book.getLocation().isEmpty()) {
                textLocation.setText(context.getString(R.string.label_location_value, book.getLocation()));
                textLocation.setVisibility(View.VISIBLE);
            } else {
                textLocation.setVisibility(View.GONE);
            }

            if (showComment && book.getComment() != null && !book.getComment().isEmpty()) {
                textComment.setText(context.getString(R.string.label_comment_value, book.getComment()));
                textComment.setVisibility(View.VISIBLE);
            } else {
                textComment.setVisibility(View.GONE);
            }

            // Load cover photo from the URI
            if (book.getPhotoURI() != null) {
                Glide.with(context)
                        .load(android.net.Uri.parse(book.getPhotoURI()))
                        .placeholder(R.drawable.baseline_menu_book_24)
                        .error(R.drawable.baseline_menu_book_24)
                        .into(ivBookImage);
            } else {
                Glide.with(context).clear(ivBookImage);
                ivBookImage.setImageResource(R.drawable.baseline_menu_book_24);
            }

            // Color the item based on the status
            layout.setBackgroundResource(statusColor(book.getStatus()));

            // Bind the listeners to actions
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookClick(bookWithAuthors);
                }
            });
            btnInfo.setOnClickListener(v -> showOverflowMenu(v, bookWithAuthors));
        }

        /** Shows the menu for this book item. */
        private void showOverflowMenu(View anchor, BookWithAuthors book) {
            PopupMenu popupMenu = new PopupMenu(anchor.getContext(), anchor);
            popupMenu.inflate(R.menu.item_book_menu);
            popupMenu.setOnMenuItemClickListener(menuItem -> {
                if (listener == null) {
                    return false;
                }
                int itemId = menuItem.getItemId();
                BookStatus newStatus = getBookStatusFromMenuItem(itemId);
                if (newStatus != null) {
                    listener.onStatusChange(book, newStatus);
                    return true;
                } else if (itemId == R.id.actionDeleteBook) {
                    listener.onDeleteBook(book);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        }

        /** Get the BookStatus for the item with the given itemId. */
        private BookStatus getBookStatusFromMenuItem(int itemId) {
            if (itemId == R.id.itemStatusOwned) {
                return BookStatus.OWNED;
            } else if (itemId == R.id.itemStatusReading) {
                return BookStatus.READING;
            } else if (itemId == R.id.itemStatusRead) {
                return BookStatus.READ;
            } else if (itemId == R.id.itemStatusWishlist) {
                return BookStatus.WISHLIST;
            }
            return null;
        }
    }
}
