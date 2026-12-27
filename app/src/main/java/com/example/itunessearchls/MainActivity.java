package com.example.itunessearchls;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initializeToolbar();
        loadSearchFragment();
    }

    private void initializeToolbar() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        Map<Integer, Runnable> fragmentActions = new HashMap<>();
        fragmentActions.put(R.id.bSearchSongsFragment, this::loadSearchFragment);
        fragmentActions.put(R.id.bGuessSongsFragment, this::loadGuessSongFragment);
        fragmentActions.put(R.id.bFavoritesSongsFragment, this::loadFavoritesSongsFragment);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Runnable action = fragmentActions.get(item.getItemId());
            if (action != null) {
                action.run();
                return true;
            }
            return false;
        });

        View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Rect r = new Rect();
            rootView.getWindowVisibleDisplayFrame(r);

            int screenHeight = rootView.getRootView().getHeight();
            int visibleHeight = r.height();
            int heightDiff = screenHeight - visibleHeight;

            // Hide bottom navigation when the soft keyboard is visible (height diff > 200dp)
            float density = getResources().getDisplayMetrics().density;
            int threshold = (int)(200 * density);

            if (heightDiff > threshold) {
                bottomNavigationView.setVisibility(View.GONE);
            } else {
                bottomNavigationView.setVisibility(View.VISIBLE);
            }
        });

    }

    private void loadSearchFragment() {
        SearchFragment searchFragment = new SearchFragment();
        Bundle bundle = new Bundle();
        searchFragment.setArguments(bundle);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, searchFragment)
                .commit();
    }

    private void loadGuessSongFragment() {
        GuessSongFragment guessSongFragment = new GuessSongFragment();
        Bundle bundle = new Bundle();
        guessSongFragment.setArguments(bundle);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, guessSongFragment)
                .commit();
    }

    private void loadFavoritesSongsFragment() {
        FavouriteSongsFragment favouriteSongsFragment = new FavouriteSongsFragment();
        Bundle bundle = new Bundle();
        favouriteSongsFragment.setArguments(bundle);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, favouriteSongsFragment)
                .commit();
    }
}