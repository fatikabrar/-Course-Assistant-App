package com.example.omkar.android.fragments;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.example.omkar.android.CourseActivity;
import com.example.omkar.android.R;
import com.example.omkar.android.helpers.DatabaseHelper;

import java.util.ArrayList;

/**
 * Created by dibyadarshan on 23/3/18.
 */
public class AddMarksFragment extends Fragment {

    // view of fragment
    View view;
    private ArrayList<StudentMarks> mStudentMarksList;
    private DatabaseHelper mDatabaseHelper;
    private String mCourseCode;
    private int mStudentCount;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // configure Toolbar in Course Activity
        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("Add Marks");
            ((CourseActivity) getActivity()).setViewHidden(true, R.color.white);
        }

        fillStudentList();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_add_marks, container, false);

        // get table layout
        TableLayout marksTable = view.findViewById(R.id.marksTable);
        for (int i = 0; i < mStudentCount; i++) {
            // create new row
            TableRow row = new TableRow(getActivity());
            TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT);
            layoutParams.setMargins(0, 0, 8, 0);
            row.setLayoutParams(layoutParams);

            // edit text for insem marks
            EditText insemEditText = new EditText(getActivity());
            insemEditText.setTag("insem" + i);
            insemEditText.setWidth(16);
            insemEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

            // edit text for endsem marks
            EditText endsemEditText = new EditText(getActivity());
            endsemEditText.setTag("endsem" + i);
            endsemEditText.setWidth(16);
            endsemEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

            // id
            TextView idText = new TextView(getActivity());
            idText.setText(String.valueOf(i + 1));
            idText.setGravity(Gravity.CENTER_HORIZONTAL);
            idText.setTypeface(null, Typeface.BOLD);
            idText.setTextSize(18);

            row.addView(idText);
            row.addView(insemEditText);
            row.addView(endsemEditText);

            marksTable.addView(row, i);
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // replaces the deprecated setHasOptionsMenu / onCreateOptionsMenu / onOptionsItemSelected
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();

                if (id == android.R.id.home) {
                    goBack();
                    return true;
                } else if (id == R.id.save) {
                    saveMarks();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    /**
     * Navigate back (replaces deprecated Activity.onBackPressed())
     */
    private void goBack() {
        if (getActivity() != null) {
            getActivity().getOnBackPressedDispatcher().onBackPressed();
        }
    }

    /**
     * Helper to fill student list array from database
     */
    private void fillStudentList() {
        // instantiate student list
        mStudentMarksList = new ArrayList<>();

        // get the course code
        if (getActivity() != null && getActivity().getIntent() != null) {
            Bundle courseInfo = getActivity().getIntent().getExtras();
            if (courseInfo != null) {
                mCourseCode = courseInfo.getString("courseCode");
            }
        }

        // get student count
        mDatabaseHelper = DatabaseHelper.getInstance(getActivity());
        mStudentCount = mDatabaseHelper.getStudentCount(mCourseCode);

        // fill student list
        for (int i = 0; i < mStudentCount; ++i) {
            mStudentMarksList.add(new StudentMarks(String.valueOf(i + 1)));
        }
    }

    /**
     * Save marks in database
     */
    private void saveMarks() {
        // get db instance
        mDatabaseHelper = DatabaseHelper.getInstance(getActivity());

        // accumulate entered marks
        for (int i = 0; i < mStudentCount; i++) {
            // get marks fields
            EditText insemEditText = view.findViewWithTag("insem" + i);
            EditText endsemEditText = view.findViewWithTag("endsem" + i);

            if (insemEditText.getText().toString().isEmpty() || endsemEditText.getText().toString().isEmpty()) {
                Toast.makeText(getActivity(), "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // add to list
            mStudentMarksList.get(i).setInsem(Float.parseFloat(insemEditText.getText().toString()));
            mStudentMarksList.get(i).setEndsem(Float.parseFloat(endsemEditText.getText().toString()));
        }

        // save in database
        mDatabaseHelper.addMarks(mCourseCode, mStudentMarksList);
        Toast.makeText(getActivity(), "Saved!", Toast.LENGTH_SHORT).show();
        goBack();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Reset Course Activity Toolbar
        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("TITLE");
            ((CourseActivity) getActivity()).setViewHidden(false, R.color.background);
        }
    }

    /**
     * Class template for Marks of Student
     */
    public static class StudentMarks {

        private String id;
        private float insem;
        private float endsem;

        public StudentMarks(String name) {
            this.id = name;
            this.insem = 0;
            this.endsem = 0;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public float getInsem() {
            return insem;
        }

        public void setInsem(float insem) {
            this.insem = insem;
        }

        public float getEndsem() {
            return endsem;
        }

        public void setEndsem(float endsem) {
            this.endsem = endsem;
        }
    }
}