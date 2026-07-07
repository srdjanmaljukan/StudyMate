package com.example.studymate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.fragments.ContactsFragment;
import com.example.studymate.fragments.HomeFragment;
import com.example.studymate.fragments.ProfileFragment;
import com.example.studymate.fragments.ScheduleFragment;
import com.example.studymate.fragments.SubjectsFragment;
import com.example.studymate.fragments.TasksFragment;
import com.example.studymate.utils.SharedPrefManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private BottomNavigationView bottomNav;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupToolbar();
        setupNavDrawer();
        setupBottomNav();
        updateNavHeader();

        // Učitaj početni fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), getString(R.string.nav_home));
            bottomNav.setSelectedItemId(R.id.nav_home);
        }

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottomNav);
        navigationView = findViewById(R.id.navigationView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    private void setupNavDrawer() {
        drawerToggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_home, R.string.nav_home
        );
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.drawer_subjects) {
                loadFragment(new SubjectsFragment(), getString(R.string.nav_subjects));
            } else if (id == R.id.drawer_contacts) {
                loadFragment(new ContactsFragment(), getString(R.string.nav_contacts));
            } else if (id == R.id.drawer_settings) {
                // TODO: Settings u narednoj fazi
            } else if (id == R.id.drawer_about) {
                // TODO: About u narednoj fazi
            } else if (id == R.id.drawer_logout) {
                showLogoutDialog();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment(), getString(R.string.nav_home));
            } else if (id == R.id.nav_tasks) {
                loadFragment(new TasksFragment(), getString(R.string.nav_tasks));
            } else if (id == R.id.nav_schedule) {
                loadFragment(new ScheduleFragment(), getString(R.string.nav_schedule));
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment(), getString(R.string.nav_profile));
            }

            return true;
        });
    }

    private void loadFragment(Fragment fragment, String title) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    private void updateNavHeader() {
        View headerView = navigationView.getHeaderView(0);
        TextView tvName = headerView.findViewById(R.id.tvNavName);
        TextView tvEmail = headerView.findViewById(R.id.tvNavEmail);

        SharedPrefManager prefs = SharedPrefManager.getInstance(this);
        tvName.setText(prefs.getUserName());
        tvEmail.setText(prefs.getUserEmail());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_logout_title))
                .setMessage(getString(R.string.dialog_logout_message))
                .setPositiveButton("Da", (dialog, which) -> {
                    SharedPrefManager.getInstance(this).logout();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Ne", null)
                .show();
    }
}