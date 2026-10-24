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

public class BookAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_BOOK = 1;

    public interface BookActionListener {
        void onBookClick(BookWithAuthors book);
        void onStatusChange(BookWithAuthors book, BookStatus newStatus);
        void onDeleteBook(BookWithAuthors book);
    }

    private final List<ListItem> items = new ArrayList<>();
    private final BookActionListener listener;
    private final boolean showComment;

    public BookAdapter(BookActionListener listener, boolean showComment) {
        this.listener = listener;
        this.showComment = showComment;
    }

    public void submitList(List<ListItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType() == ListItem.Type.HEADER ? VIEW_TYPE_HEADER : VIEW_TYPE_BOOK;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.item_header, parent, false));
        }
        return new BookViewHolder(inflater.inflate(R.layout.item_book, parent, false));
    }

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

    private static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView textHeader;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            textHeader = itemView.findViewById(R.id.tvHeader);
        }

        void bind(String text) {
            textHeader.setText(text);
        }
    }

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

            if (book.getPhotoURI() != null) {
                Glide.with(context)
                        .load(android.net.Uri.parse(book.getPhotoURI()))
                        .placeholder(R.drawable.baseline_menu_book_24)
                        .error(R.drawable.baseline_menu_book_24)
                        .centerCrop()
                        .into(ivBookImage);
            } else {
                Glide.with(context).clear(ivBookImage);
                ivBookImage.setImageResource(R.drawable.baseline_menu_book_24);
            }

            // Color the item based on the status
            layout.setBackgroundResource(statusColor(book.getStatus()));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookClick(bookWithAuthors);
                }
            });
            btnInfo.setOnClickListener(v -> showOverflowMenu(v, bookWithAuthors));
        }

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
