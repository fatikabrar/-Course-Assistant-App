package com.example.omkar.android;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import com.example.omkar.android.adapters.CoursesAdapter;
import com.example.omkar.android.fragments.AddCourseFragment;
import com.example.omkar.android.fragments.BackupFragment;
import com.example.omkar.android.fragments.DocumentSimilarityFragment;
import com.example.omkar.android.fragments.HelpAndFeedbackFragment;
import com.example.omkar.android.helpers.DatabaseHelper;
import com.example.omkar.android.interfaces.CoursesViewInterface;
import com.example.omkar.android.models.Course;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class CoursesActivity extends AppCompatActivity implements CoursesViewInterface {

    private DrawerLayout mDrawerLayout;
    private FloatingActionButton mAddCourseFab;
    private Class mCurrentFragmentClass;
    private DatabaseHelper mDbHelper;

    private ArrayList<String[]> mCourseCodeList;
    private CoursesAdapter mCoursesAdapter;
    private ListView mListView;

    private static final String EMAIL_BODY = "\n\nSent from: Course Assistant";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        mDrawerLayout = findViewById(R.id.drawer_layout);

        displayCourses();

        initToolbar("Courses", R.drawable.ic_menu);
        initSideNav();
        initAddCourseFab();
    }

    private void displayCourses() {
        mCourseCodeList = new ArrayList<>();

        mDbHelper = DatabaseHelper.getInstance(this);
        Cursor c = mDbHelper.getCourseInfo();

        if (c.moveToFirst()){
            do {
                mCourseCodeList.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3)});
            } while(c.moveToNext());
        }
        c.close();

        mCoursesAdapter = new CoursesAdapter(this, mCourseCodeList);
        mListView = findViewById(R.id.courses_list_view);
        mListView.setAdapter(mCoursesAdapter);

        mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent courseIntent = new Intent(CoursesActivity.this, CourseActivity.class);
                String[] courseInfo = mCourseCodeList.get(position);

                courseIntent.putExtra("courseCode", courseInfo);
                courseIntent.putExtra("courseName", courseInfo);
                courseIntent.putExtra("emailCr", courseInfo);
                courseIntent.putExtra("emailTa", courseInfo);
                startActivity(courseIntent);
            }
        });
    }

    @Override
    public void insertNewCourse(Course course) {
        mCourseCodeList.add(new String[]{course.getmCourseCode(), course.getmCourseName(), course.getmEmailCr(), course.getmEmailTa()});
        mCoursesAdapter.notifyDataSetChanged();

        mDbHelper.insertCourse(course);

        // Syncs data straight to your personal Firebase Realtime Database
        DatabaseReference firebaseDb = FirebaseDatabase.getInstance().getReference("courses");
        String courseId = firebaseDb.push().getKey();
        if (courseId != null) {
            firebaseDb.child(courseId).setValue(course);
        }

        Toast.makeText(this, "Saved to Cloud!", Toast.LENGTH_SHORT).show();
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
    public boolean onOptionsItemSelected(MenuItem item) {
        Fragment currentFragment = getFragmentManager()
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

        return super.onOptionsItemSelected(item);
    }

    private void initAddCourseFab() {
        mAddCourseFab = findViewById(R.id.addCourseFab);
        mAddCourseFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Remove the strict stack constraint so the fragment can open safely
                AddCourseFragment mAddCourseFragment = new AddCourseFragment();
                FragmentManager manager = getFragmentManager();
                FragmentTransaction transaction = manager.beginTransaction();

                // Hide the main list view container to show the input card fragment
                setViewHidden(true, 0);

                transaction.replace(R.id.fragContainer, mAddCourseFragment, "Add New Course Fragment");
                transaction.addToBackStack("Add New Course Fragment");
                transaction.commit();

                mCurrentFragmentClass = AddCourseFragment.class;
            }
        });
    }

    @Override
    public void setViewHidden(boolean hidden, int colorResId) {
        if (mListView != null) {
            mListView.setVisibility(hidden ? View.GONE : View.VISIBLE);
        }
        View container = findViewById(R.id.fragContainer);
        if (container != null) {
            container.setVisibility(hidden ? View.VISIBLE : View.GONE);
            if (hidden && colorResId != 0) {
                try {
                    container.setBackgroundColor(getResources().getColor(colorResId));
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
            navigationView.setNavigationItemSelectedListener(
                    new NavigationView.OnNavigationItemSelectedListener() {
                        @Override
                        public boolean onNavigationItemSelected(MenuItem menuItem) {
                            selectDrawerItem(menuItem);
                            return true;
                        }
                    });
        }
    }

    private void selectDrawerItem(MenuItem menuItem) {
        Fragment fragment = null;
        Class fragmentClass = null;
        String tag = "";

        String title = menuItem.getTitle() != null ? menuItem.getTitle().toString().toLowerCase() : "";

        // Handle the logout action safely using full library references
        if (title.contains("logout") || title.contains("sign out") || title.contains("signout")) {
            com.firebase.ui.auth.AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@androidx.annotation.NonNull com.google.android.gms.tasks.Task<Void> task) {
                            // Use an Explicit Intent to bounce back to MainActivity (Login)
                            Intent logoutIntent = new Intent(CoursesActivity.this, MainActivity.class);
                            logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(logoutIntent);
                            finish();
                        }
                    });
            return;
        }

        // Completely safe string fallback evaluation for other menu selections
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
                fragment = (Fragment) fragmentClass.newInstance();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (fragment != null) {
            FragmentManager fragmentManager = getFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragContainer, fragment, tag)
                    .addToBackStack(tag)
                    .commit();

            mCurrentFragmentClass = fragmentClass;
        }

        menuItem.setChecked(true);
        setTitle(menuItem.getTitle());
        mDrawerLayout.closeDrawers();
    }


}
