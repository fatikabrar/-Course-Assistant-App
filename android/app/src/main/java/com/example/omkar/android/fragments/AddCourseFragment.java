package com.example.omkar.android.fragments;

import android.app.Fragment;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.example.omkar.android.CoursesActivity;
import com.example.omkar.android.R;
import com.example.omkar.android.models.Course;

/**
 * Created by omkar on 12-Mar-18.
 */

public class AddCourseFragment extends Fragment {

    // view of fragment
    View view;
    private EditText mCourseNameEditText;
    private EditText mCourseCodeEditText;
    private EditText mStudentCountEditText;
    private EditText mEmailCrEditText;
    private EditText mEmailTaEditText;
    private Course mCourse;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_add_course, container, false);

        View saveButton = view.findViewById(R.id.saveCourseButton);
        saveButton.setOnClickListener(v -> saveCourse());

        return view;
    }



    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }


    /**
     * Create and save Course object
     */
    private void saveCourse() {
        // get value from input fields
        mCourseNameEditText = view.findViewById(R.id.courseNameEdit);
        mCourseCodeEditText = view.findViewById(R.id.courseCodeEdit);
        mStudentCountEditText = view.findViewById(R.id.studentCountEdit);
        mEmailCrEditText = view.findViewById(R.id.emailCrEdit);
        mEmailTaEditText = view.findViewById(R.id.emailTaEdit);

        if (mCourseNameEditText.getText().toString().equals("") || mStudentCountEditText.getText().toString().equals("") || mCourseCodeEditText.getText().toString().equals("") || mEmailCrEditText.getText().toString().equals("") || mEmailTaEditText.getText().toString().equals("")) {
            Toast.makeText(getActivity(), "Please fill all fields", Toast.LENGTH_SHORT).show();
        }
        else {
            if (Patterns.EMAIL_ADDRESS.matcher(mEmailCrEditText.getText()).matches() && Patterns.EMAIL_ADDRESS.matcher(mEmailTaEditText.getText()).matches()) {
                // create Course object
                mCourse = new Course(mCourseNameEditText.getText().toString(), mCourseCodeEditText.getText().toString(), Integer.parseInt(mStudentCountEditText.getText().toString()), mEmailCrEditText.getText().toString(), mEmailTaEditText.getText().toString());
                // save object in Courses Activity
                ((CoursesActivity)getActivity()).insertNewCourse(mCourse);
                // return back
                getActivity().onBackPressed();
            }
            else {
                Toast.makeText(getActivity(), "Please fill a valid email address", Toast.LENGTH_SHORT).show();
            }
        }
    }


    /**
     * Inflate menu items into views
     * @param menu menu xml
     * @param inflater inflater obj
     */
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }


    /**
     * Toolbar Item selection Handler
     * @param item in toolbar
     * @return true: to hold and exit, false: to fall through
     */

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            getActivity().onBackPressed();
            return true;
        } else if (id == R.id.save) {
            // Save course
            saveCourse();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResume() {
        super.onResume();

        Log.d("RESUME ADD COURSE FRAG", "IN");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("DESTROY ADD COURSE FRAG", "IN");
        // Reset Courses Activity Toolbar
        ((CoursesActivity)getActivity()).setDrawerLocked(false);
        ((CoursesActivity)getActivity()).initToolbar("Courses", R.drawable.ic_menu);
        ((CoursesActivity)getActivity()).setFabHidden(false);
        ((CoursesActivity)getActivity()).setViewHidden(false, R.color.background);
    }
}




