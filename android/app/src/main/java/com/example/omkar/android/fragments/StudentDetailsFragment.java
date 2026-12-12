package com.example.omkar.android.fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.omkar.android.CourseActivity;
import com.example.omkar.android.R;
import com.example.omkar.android.adapters.StudentDetailsAdapter;
import com.example.omkar.android.helpers.DatabaseHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Created by omkar on 23-Mar-18.
 */
public class StudentDetailsFragment extends Fragment {

    // view of fragment
    View view;
    private DatabaseHelper mDatabaseHelper;
    private String mCourseCode;
    private ArrayList<String[]> mStudentDetailsList;
    private StudentDetailsAdapter mStudentDetailsAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // configure Toolbar in Course Activity
        setHasOptionsMenu(true);
        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("Student Details");
            ((CourseActivity) getActivity()).setViewHidden(true, R.color.white);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_student_details, container, false);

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

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mStudentDetailsAdapter = new StudentDetailsAdapter(getActivity(), mStudentDetailsList);
        ListView studentDetailsList = view.findViewById(R.id.list_student_details);
        if (studentDetailsList != null) {
            studentDetailsList.setAdapter(mStudentDetailsAdapter);
        }
    }

    /**
     * Sort mStudentDetailsList by marks
     */
    private void sortByMarks() {
        Collections.sort(mStudentDetailsList, new Comparator<String[]>() {
            @Override
            public int compare(String[] s1, String[] s2) {
                return Float.valueOf(s1[2]).compareTo(Float.valueOf(s2[2]));
            }
        });
        if (mStudentDetailsAdapter != null) {
            mStudentDetailsAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Sort mStudentDetailsList by attendance %
     */
    private void sortByAttendance() {
        Collections.sort(mStudentDetailsList, new Comparator<String[]>() {
            @Override
            public int compare(String[] s1, String[] s2) {
                return s2[3].compareTo(s1[3]);
            }
        });
        if (mStudentDetailsAdapter != null) {
            mStudentDetailsAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_overflow, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
            return true;
        } else if (id == R.id.sort_marks) {
            sortByMarks();
            return true;
        } else if (id == R.id.sort_attendance) {
            sortByAttendance();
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