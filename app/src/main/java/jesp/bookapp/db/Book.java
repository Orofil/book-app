package jesp.bookapp.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Book entity.
 * <p>
 * Stores an ID, title, subtitle, location, publishing year, publisher, page count,
 * comment, a photo and {@link BookStatus}.
 */
@Entity
public class Book {

    @PrimaryKey(autoGenerate = true)
    private int ID;

    @NonNull
    private String title = "";
    private String subtitle;
    /** Description of where the book is located/stored. */
    private String location;
    private Integer year;
    private String publisher;
    private Integer pageCount;
    private String comment;
    private String photoURI;

    @NonNull
    private BookStatus status = BookStatus.OWNED;

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getPhotoURI() {
        return photoURI;
    }

    public void setPhotoURI(String photoURI) {
        this.photoURI = photoURI;
    }

    @NonNull
    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(@NonNull BookStatus status) {
        this.status = status;
    }
}
