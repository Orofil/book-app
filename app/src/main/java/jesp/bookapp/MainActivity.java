package jesp.bookapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import android.os.Bundle;

import jesp.bookapp.db.Database;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static Database db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_books) {
                fragment = new BookListFragment();
            } else if (itemId == R.id.nav_reading_list) {
                fragment = new ReadingListFragment();
            } else if (itemId == R.id.nav_search) {
                // TODO
                return false;
            } else {
                return false;
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frameLayoutMain, fragment)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_books);
        }

        db = Room.databaseBuilder(
                getApplicationContext(),
                Database.class,
                "book-app-db").allowMainThreadQueries()
                .fallbackToDestructiveMigration()
                .build();
    }
}