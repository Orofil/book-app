package jesp.bookapp.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Book author entity.<p>Stores an ID and a unique name. */
@Entity(indices = {@Index(value = "name", unique = true)})
public class Author {

    @PrimaryKey(autoGenerate = true)
    private int ID;

    @NonNull
    private String name = "";

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }
}
