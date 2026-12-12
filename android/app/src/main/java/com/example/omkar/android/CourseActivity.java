package com.example.omkar.android;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.omkar.android.fragments.AddAttendanceFragment;
import com.example.omkar.android.fragments.SearchByStudentIdFragment;
import com.example.omkar.android.fragments.StudentDetailsFragment;
import com.example.omkar.android.fragments.ViewAttendanceFragment;

public class CourseActivity extends AppCompatActivity {

    private String mCourseCode, mCourseName, mEmailCr, mEmailTa;
    private String mMainTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course);

        Intent intent = getIntent();
        mCourseCode = intent.getStringExtra("courseCode");
        mCourseName = intent.getStringExtra("courseName");
        mEmailCr = intent.getStringExtra("emailCr");
        mEmailTa = intent.getStringExtra("emailTa");

        mMainTitle = mCourseCode + " - " + mCourseName;
        initToolbar(mMainTitle);

        findViewById(R.id.addAttendance).setOnClickListener(v ->
                openFragment(new AddAttendanceFragment(), "Add Attendance Fragment"));
        findViewById(R.id.viewAttendance).setOnClickListener(v ->
                openFragment(new ViewAttendanceFragment(), "View Attendance Fragment"));
        findViewById(R.id.viewStudentDetails).setOnClickListener(v ->
                openFragment(new StudentDetailsFragment(), "Student Details Fragment"));
        findViewById(R.id.searchByStudentId).setOnClickListener(v ->
                openFragment(new SearchByStudentIdFragment(), "Search Student Fragment"));

        // show the dashboard again when the last fragment is popped
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
                setViewHidden(false, 0);
                initToolbar(mMainTitle);
            }
        });
    }

    private void openFragment(Fragment fragment, String tag) {
        setViewHidden(true, 0);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragContainer, fragment, tag)
                .addToBackStack(tag)
                .commit();
    }

    // Called by the fragments
    public void initToolbar(String title) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle(title);
        }
    }

    // Called by the fragments: hide the dashboard and show the fragment container (or the reverse)
    public void setViewHidden(boolean hidden, int colorResId) {
        View dashboard = findViewById(R.id.dashboardScrollView);
        View container = findViewById(R.id.fragContainer);
        if (dashboard != null) {
            dashboard.setVisibility(hidden ? View.GONE : View.VISIBLE);
        }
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

    // android:onClick handlers from activity_course.xml
    public void contactMailCr(View view) {
        sendMail(mEmailCr);
    }

    public void contactMailTa(View view) {
        sendMail(mEmailTa);
    }

    private void sendMail(String address) {
        if (address == null || address.trim().isEmpty()) {
            Toast.makeText(this, "No email address saved", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent mail = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + address));
        try {
            startActivity(mail);
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    public String getCourseCode() { return mCourseCode; }
    public String getCourseName() { return mCourseName; }
    public String getEmailCr() { return mEmailCr; }
    public String getEmailTa() { return mEmailTa; }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}