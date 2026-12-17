package com.example.omkar.android;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.omkar.android.adapters.CoursesAdapter;
import com.example.omkar.android.fragments.AddCourseFragment;
import com.example.omkar.android.fragments.BackupFragment;
import com.example.omkar.android.fragments.DocumentSimilarityFragment;
import com.example.omkar.android.fragments.HelpAndFeedbackFragment;
import com.example.omkar.android.helpers.DatabaseHelper;
import com.example.omkar.android.interfaces.CoursesViewInterface;
import com.example.omkar.android.models.Course;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class CoursesActivity extends AppCompatActivity implements CoursesViewInterface {

    private static final String TAG = "CoursesActivity";

    private DrawerLayout mDrawerLayout;
    private FloatingActionButton mAddCourseFab;
    private DatabaseHelper mDbHelper;

    private ArrayList<String[]> mCourseCodeList;
    private CoursesAdapter mCoursesAdapter;
    private ListView mListView;

    private ArrayList<String[]> mCloudCourseList;
    private CoursesAdapter mCloudAdapter;
    private TabLayout mTabLayout;
    private boolean mShowingCloud = false;

    private boolean mCourseListVisible = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        mDrawerLayout = findViewById(R.id.drawer_layout);

        displayCourses();

        initToolbar("Courses", R.drawable.ic_menu);
        initSideNav();
        initAddCourseFab();
        initTabs();

        android.content.SharedPreferences prefs =
                getSharedPreferences("app_prefs", MODE_PRIVATE);
        String last = prefs.getString("last_opened", "first time");
        Toast.makeText(this, "Last opened: " + last, Toast.LENGTH_LONG).show();
        prefs.edit()
                .putString("last_opened", new java.util.Date().toString())
                .apply();
    }

    private void displayCourses() {
        mCourseCodeList = new ArrayList<>();

        mDbHelper = DatabaseHelper.getInstance(this);
        Cursor c = mDbHelper.getCourseInfo();

        if (c.moveToFirst()) {
            do {
                mCourseCodeList.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3)});
            } while (c.moveToNext());
        }
        c.close();

        mCoursesAdapter = new CoursesAdapter(this, mCourseCodeList);
        mCoursesAdapter.setOnCourseActionListener(new CoursesAdapter.OnCourseActionListener() {
            @Override
            public void onOpenCourse(int position) {
                openCourse(position);
            }

            @Override
            public void onDeleteCourse(int position) {
                confirmDeleteCourse(position);
            }
        });

        mListView = findViewById(R.id.courses_list_view);
        mListView.setAdapter(mCoursesAdapter);

        registerForContextMenu(mListView);

        mListView.setOnItemClickListener((parent, view, position, id) -> {
            if (mShowingCloud) {
                String[] cloudInfo = mCloudCourseList.get(position);
                Toast.makeText(this, getString(R.string.cloud_course_info, cloudInfo[0]), Toast.LENGTH_SHORT).show();
            } else {
                openCourse(position);
            }
        });
    }

    private void openCourse(int position) {
        Intent courseIntent = new Intent(CoursesActivity.this, CourseActivity.class);
        String[] courseInfo = mCourseCodeList.get(position);

        courseIntent.putExtra("courseCode", courseInfo[0]);
        courseIntent.putExtra("courseName", courseInfo[1]);
        courseIntent.putExtra("emailCr", courseInfo[2]);
        courseIntent.putExtra("emailTa", courseInfo[3]);
        startActivity(courseIntent);
    }

    private void confirmDeleteCourse(int position) {
        if (position < 0 || position >= mCourseCodeList.size()) {
            return;
        }
        final String[] courseInfo = mCourseCodeList.get(position);
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_course_title)
                .setMessage(getString(R.string.delete_course_message, courseInfo[0]))
                .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                    mDbHelper.deleteCourse(courseInfo[0]);
                    mCourseCodeList.remove(courseInfo);
                    mCoursesAdapter.notifyDataSetChanged();
                    Toast.makeText(this, R.string.course_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void reloadLocalCourses() {
        mCourseCodeList.clear();
        Cursor c = mDbHelper.getCourseInfo();
        if (c.moveToFirst()) {
            do {
                mCourseCodeList.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3)});
            } while (c.moveToNext());
        }
        c.close();
        mCoursesAdapter.notifyDataSetChanged();
    }

    // ---------------------------------------------------------------- tabs

    private void initTabs() {
        mCloudCourseList = new ArrayList<>();
        mCloudAdapter = new CoursesAdapter(this, mCloudCourseList);
        mCloudAdapter.setShowOverflow(false);

        mTabLayout = findViewById(R.id.coursesTabLayout);
        mTabLayout.addTab(mTabLayout.newTab().setText(R.string.tab_courses));
        mTabLayout.addTab(mTabLayout.newTab().setText(R.string.tab_cloud_courses));

        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 1) {
                    showCloudCourses();
                } else {
                    showLocalCourses();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                if (tab.getPosition() == 1) {
                    loadCloudCourses();
                }
            }
        });
    }

    private void showLocalCourses() {
        mShowingCloud = false;
        mListView.setAdapter(mCoursesAdapter);
        invalidateOptionsMenu();
    }

    private void showCloudCourses() {
        mShowingCloud = true;
        mListView.setAdapter(mCloudAdapter);
        invalidateOptionsMenu();
        loadCloudCourses();
    }

    private void loadCloudCourses() {
        FirebaseDatabase.getInstance().getReference("courses")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        mCloudCourseList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            try {
                                Course course = child.getValue(Course.class);
                                if (course != null) {
                                    mCloudCourseList.add(new String[]{course.getmCourseCode(), course.getmCourseName(),
                                            course.getmEmailCr(), course.getmEmailTa()});
                                }
                            } catch (DatabaseException e) {
                                Log.e(TAG, "Skipping unreadable cloud course " + child.getKey(), e);
                            }
                        }
                        mCloudAdapter.notifyDataSetChanged();
                        if (mCloudCourseList.isEmpty() && mShowingCloud) {
                            Toast.makeText(CoursesActivity.this, R.string.cloud_courses_empty, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Cloud courses cancelled: " + error.getMessage());
                        Toast.makeText(CoursesActivity.this, R.string.cloud_courses_failed, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ---------------------------------------------------------------- menus

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_courses, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem refresh = menu.findItem(R.id.action_refresh);
        MenuItem sort = menu.findItem(R.id.action_sort_name);
        if (refresh != null) {
            refresh.setVisible(mCourseListVisible);
        }
        if (sort != null) {
            sort.setVisible(mCourseListVisible && !mShowingCloud);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.courses_list_view && !mShowingCloud
                && menuInfo instanceof AdapterView.AdapterContextMenuInfo) {
            int position = ((AdapterView.AdapterContextMenuInfo) menuInfo).position;
            if (position >= 0 && position < mCourseCodeList.size()) {
                menu.setHeaderTitle(mCourseCodeList.get(position)[0]);
                getMenuInflater().inflate(R.menu.menu_course_item, menu);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo) {
            int position = ((AdapterView.AdapterContextMenuInfo) item.getMenuInfo()).position;
            int id = item.getItemId();
            if (id == R.id.action_open) {
                openCourse(position);
                return true;
            } else if (id == R.id.action_delete) {
                confirmDeleteCourse(position);
                return true;
            }
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void insertNewCourse(Course course) {
        Log.d(TAG, "insertNewCourse called");
        mCourseCodeList.add(new String[]{course.getmCourseCode(), course.getmCourseName(), course.getmEmailCr(), course.getmEmailTa()});
        mCoursesAdapter.notifyDataSetChanged();

        mDbHelper.insertCourse(course);

        DatabaseReference firebaseDb = FirebaseDatabase.getInstance().getReference("courses");
        String courseId = firebaseDb.push().getKey();
        if (courseId != null) {
            firebaseDb.child(courseId).setValue(course)
                    .addOnSuccessListener(a ->
                            Toast.makeText(this, "Cloud save OK", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Cloud save failed", e);
                        Toast.makeText(this, "Cloud save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }

        if (mShowingCloud && mTabLayout != null && mTabLayout.getTabAt(0) != null) {
            mTabLayout.getTabAt(0).select();
        }
    }

    public void setDrawerLocked(boolean locked) {
        if (mDrawerLayout != null) {
            int lockMode = locked ? DrawerLayout.LOCK_MODE_LOCKED_CLOSED : DrawerLayout.LOCK_MODE_UNLOCKED;
            mDrawerLayout.setDrawerLockMode(lockMode);
        }
    }

    public void setFabHidden(boolean hidden) {
        if (mAddCourseFab != null) {
            if (hidden) {
                mAddCourseFab.hide();
            } else {
                mAddCourseFab.show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentByTag("Add New Course Fragment");

        if (currentFragment != null
                && currentFragment.onOptionsItemSelected(item)) {
            return true;
        }

        int id = item.getItemId();

        if (id == android.R.id.home) {
            mDrawerLayout.openDrawer(GravityCompat.START);
            return true;
        }

        if (id == R.id.action_refresh) {
            if (mShowingCloud) {
                loadCloudCourses();
            } else {
                reloadLocalCourses();
                Toast.makeText(this, R.string.courses_refreshed, Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        if (id == R.id.action_sort_name) {
            Collections.sort(mCourseCodeList, (a, b) -> String.CASE_INSENSITIVE_ORDER.compare(a[1], b[1]));
            mCoursesAdapter.notifyDataSetChanged();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void initAddCourseFab() {
        mAddCourseFab = findViewById(R.id.addCourseFab);
        mAddCourseFab.setOnClickListener(v -> {
            AddCourseFragment addCourseFragment = new AddCourseFragment();
            FragmentManager manager = getSupportFragmentManager();
            FragmentTransaction transaction = manager.beginTransaction();

            setViewHidden(true, 0);

            transaction.replace(R.id.fragContainer, addCourseFragment, "Add New Course Fragment");
            transaction.addToBackStack("Add New Course Fragment");
            transaction.commit();
        });
    }

    @Override
    public void setViewHidden(boolean hidden, int colorResId) {
        mCourseListVisible = !hidden;
        invalidateOptionsMenu();
        if (mTabLayout != null) {
            mTabLayout.setVisibility(hidden ? View.GONE : View.VISIBLE);
        }
        if (mListView != null) {
            mListView.setVisibility(hidden ? View.GONE : View.VISIBLE);
        }
        View container = findViewById(R.id.fragContainer);
        if (container != null) {
            container.setVisibility(hidden ? View.VISIBLE : View.GONE);
            if (hidden && colorResId != 0) {
                try {
                    container.setBackgroundColor(ContextCompat.getColor(this, colorResId));
                } catch (Exception e) {
                    container.setBackgroundColor(colorResId);
                }
            }
        }
    }

    public void initToolbar(String title, int ic_home) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionbar = getSupportActionBar();
        if (actionbar != null) {
            actionbar.setDisplayHomeAsUpEnabled(true);
            actionbar.setDisplayShowHomeEnabled(true);
            actionbar.setHomeAsUpIndicator(ic_home);
            actionbar.setTitle(title);
        }
        Log.d("Check init toolbar", title);
    }

    private void initSideNav() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(menuItem -> {
                selectDrawerItem(menuItem);
                return true;
            });
        }
    }

    private void selectDrawerItem(MenuItem menuItem) {
        Fragment fragment = null;
        Class<? extends Fragment> fragmentClass = null;
        String tag = "";

        String title = menuItem.getTitle() != null ? menuItem.getTitle().toString().toLowerCase() : "";
        if (title.equals("map")) {
            mDrawerLayout.closeDrawers();
            startActivity(new Intent(this,
                    com.example.omkar.android.web.MapActivity.class));
            return;
        }
        if (title.equals("books")) {
            mDrawerLayout.closeDrawers();
            startActivity(new Intent(this,
                    com.example.omkar.android.web.BooksActivity.class));
            return;
        }

        if (title.equals("browser")) {
            mDrawerLayout.closeDrawers();
            startActivity(new Intent(this,
                    com.example.omkar.android.web.BrowserActivity.class));
            return;
        }

        if (title.contains("logout") || title.contains("sign out") || title.contains("signout")) {
            com.firebase.ui.auth.AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener(task -> {
                        Intent logoutIntent = new Intent(CoursesActivity.this, MainActivity.class);
                        logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(logoutIntent);
                        finish();
                    });
            return;
        }

        if (title.contains("backup")) {
            fragmentClass = BackupFragment.class;
            tag = "Backup Fragment";
        } else if (title.contains("similarity") || title.contains("document")) {
            fragmentClass = DocumentSimilarityFragment.class;
            tag = "Similarity Fragment";
        } else if (title.contains("help") || title.contains("feedback")) {
            fragmentClass = HelpAndFeedbackFragment.class;
            tag = "Help Fragment";
        }

        try {
            if (fragmentClass != null) {
                fragment = fragmentClass.getDeclaredConstructor().newInstance();
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not create fragment", e);
        }

        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragContainer, fragment, tag)
                    .addToBackStack(tag)
                    .commit();
        }

        menuItem.setChecked(true);
        setTitle(menuItem.getTitle());
        mDrawerLayout.closeDrawers();
    }
}