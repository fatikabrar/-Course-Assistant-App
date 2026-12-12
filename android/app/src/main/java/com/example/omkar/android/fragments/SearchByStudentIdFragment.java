package com.example.omkar.android.fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.omkar.android.CourseActivity;
import com.example.omkar.android.R;
import com.example.omkar.android.helpers.DatabaseHelper;

import java.util.ArrayList;

/**
 * Created by dibyadarshan on 28/3/18.
 */
public class SearchByStudentIdFragment extends Fragment {

    // view of fragment
    View view;
    private DatabaseHelper mDatabaseHelper;
    private String mCourseCode;
    private ArrayList<String[]> mStudentDetailsList;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // configure Toolbar in Course Activity
        setHasOptionsMenu(true);
        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("Search");
            ((CourseActivity) getActivity()).setViewHidden(true, R.color.white);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_search_student, container, false);

        mStudentDetailsList = new ArrayList<>();

        // get course code
        if (getActivity() != null && getActivity().getIntent() != null) {
            Bundle courseInfo = getActivity().getIntent().getExtras();
            if (courseInfo != null) {
                mCourseCode = courseInfo.getString("courseCode");
                Log.d("COURSE CODE", mCourseCode != null ? mCourseCode : "null");
            }
        }

        // get student count for this course
        mDatabaseHelper = DatabaseHelper.getInstance(getActivity());
        int studentCount = mDatabaseHelper.getStudentCount(mCourseCode);
        // get no of days attendance has been taken for this course
        int dayCount = mDatabaseHelper.getDayCount(mCourseCode);

        // get student information
        Cursor c = mDatabaseHelper.getStudentInfo();
        if (c != null && c.moveToFirst()) {
            do {
                // check for the course code
                if (c.getString(0).equals(mCourseCode)) {
                    // found course entry
                    break;
                }
            } while (c.moveToNext());
        }

        // fill mStudentsList with the information
        if (c != null) {
            for (int i = 0; i < studentCount; i++) {
                // no of days attended
                String dates = c.getString(3);
                int dateCount = dates.length() - dates.replace(",", "").length();
                Log.d("DATE COUNT", String.valueOf(dateCount));
                Log.d("DAY COUNT", String.valueOf(dayCount));

                // add info
                float percentage = dayCount != 0 ? (float) ((dateCount * 100) / dayCount) : 0;
                mStudentDetailsList.add(new String[]{
                        String.valueOf(i + 1),
                        String.valueOf(c.getFloat(1)),
                        String.valueOf(c.getFloat(2)),
                        String.valueOf(percentage)
                });

                if (!c.moveToNext()) {
                    break;
                }
            }
            c.close();
        }

        Button searchButton = view.findViewById(R.id.searchButton);

        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText searchForId = view.findViewById(R.id.searchForId);
                String studentIdObtained = searchForId.getText().toString().trim();

                int flag = 0;

                for (int i = 0; i < mStudentDetailsList.size(); ++i) {
                    if (mStudentDetailsList.get(i)[0].equals(studentIdObtained)) {
                        flag = 1;

                        TextView studentId = view.findViewById(R.id.studentId);
                        TextView insemMarks = view.findViewById(R.id.insemMarks);
                        TextView endsemMarks = view.findViewById(R.id.endsemMarks);
                        TextView attendancePercent = view.findViewById(R.id.attendancePercent);

                        studentId.setText(mStudentDetailsList.get(i)[0]);
                        insemMarks.setText(mStudentDetailsList.get(i)[1]);
                        endsemMarks.setText(mStudentDetailsList.get(i)[2]);
                        attendancePercent.setText(mStudentDetailsList.get(i)[3]);

                        break;
                    }
                }

                if (flag == 0) {
                    Toast.makeText(getActivity(), "Invalid Input!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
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
}