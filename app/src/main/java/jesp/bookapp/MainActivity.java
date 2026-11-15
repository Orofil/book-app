package jesp.bookapp;

import static jesp.bookapp.db.Database.MIGRATION_2_3;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import jesp.bookapp.db.Database;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * The main activity that displays the other components of the application.
 * Entry point of the application.
 */
public class MainActivity extends AppCompatActivity {

    /** Main database instance. */
    public static Database db;

    /**
     * Create the toolbar, bottom navigation and its selected item listener,
     * and build the database.
     */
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
                .addMigrations(MIGRATION_2_3)
                .build();
    }

    /** Open the language menu. */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.language_menu, menu);
        return true;
    }

    /** Set the application language when it's selected in the language menu. */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menuLanguageEN) {
            setAppLocale("en");
            return true;
        } else if (itemId == R.id.menuLanguageFI) {
            setAppLocale("fi");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Set the application language. */
    private void setAppLocale(String languageTag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTag));
    }
}