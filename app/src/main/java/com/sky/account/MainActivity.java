package com.sky.account;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.sky.account.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;
    private int systemBarBottomInset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            systemBarBottomInset = systemBars.bottom;
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            binding.bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            updateBottomLayoutSpacing();
            return insets;
        });
        binding.bottomNav.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updateBottomLayoutSpacing());

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNav, navController);

            binding.fab.setOnClickListener(v -> {
                if (navController.getCurrentDestination() != null
                        && navController.getCurrentDestination().getId() == R.id.homeFragment) {
                    Bundle args = new Bundle();
                    args.putLong("recordId", -1);
                    navController.navigate(R.id.action_home_to_add, args);
                }
            });

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int id = destination.getId();
                if (id == R.id.homeFragment) {
                    binding.fab.show();
                    binding.bottomNav.setVisibility(View.VISIBLE);
                } else if (id == R.id.addRecordFragment) {
                    binding.fab.hide();
                    binding.bottomNav.setVisibility(View.GONE);
                } else {
                    binding.fab.hide();
                    binding.bottomNav.setVisibility(View.VISIBLE);
                }
                updateBottomLayoutSpacing();
            });
        }
    }

    private void updateBottomLayoutSpacing() {
        int fabMargin = getResources().getDimensionPixelSize(R.dimen.fab_margin);
        boolean bottomNavVisible = binding.bottomNav.getVisibility() == View.VISIBLE;
        int bottomNavHeight = bottomNavVisible ? binding.bottomNav.getHeight() : 0;

        CoordinatorLayout.LayoutParams containerLayoutParams =
                (CoordinatorLayout.LayoutParams) binding.navHostContainer.getLayoutParams();
        containerLayoutParams.bottomMargin = MainLayoutInsets.bottomContentMargin(
                bottomNavVisible,
                bottomNavHeight,
                systemBarBottomInset
        );
        binding.navHostContainer.setLayoutParams(containerLayoutParams);

        FrameLayout.LayoutParams fabLayoutParams =
                (FrameLayout.LayoutParams) binding.fab.getLayoutParams();
        fabLayoutParams.bottomMargin = MainLayoutInsets.fabBottomMargin(fabMargin);
        fabLayoutParams.setMarginEnd(fabMargin);
        binding.fab.setLayoutParams(fabLayoutParams);
    }
}
