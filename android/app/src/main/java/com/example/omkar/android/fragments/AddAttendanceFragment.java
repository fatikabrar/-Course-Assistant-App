package com.example.omkar.android.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.example.omkar.android.CourseActivity;
import com.example.omkar.android.R;
import com.example.omkar.android.adapters.AddAttendanceAdapter;
import com.example.omkar.android.helpers.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AddAttendanceFragment extends Fragment {

    private ListView attendanceListView;
    private DatabaseHelper databaseHelper;
    private String courseCode;
    private ArrayList<StudentAttendance> studentAttendanceList;

    /**
     * Inner class required by AddAttendanceAdapter and DatabaseHelper.
     * Public fields are kept so existing code that uses them still works,
     * and getters/setters are added for the adapter (getId, isChecked, setChecked).
     */
    public static class StudentAttendance {
        public String studentId;
        public String studentName;
        public boolean isPresent;

        public StudentAttendance(String studentId, String studentName, boolean isPresent) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.isPresent = isPresent;
        }

        public String getId() {
            return studentId;
        }

        public void setId(String studentId) {
            this.studentId = studentId;
        }

        public String getName() {
            return studentName;
        }

        public void setName(String studentName) {
            this.studentName = studentName;
        }

        public boolean isChecked() {
            return isPresent;
        }

        public void setChecked(boolean checked) {
            this.isPresent = checked;
        }
    }

    public AddAttendanceFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("Add Attendance");
            ((CourseActivity) getActivity()).setViewHidden(true, R.color.white);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_add_attendance, container, false);

        attendanceListView = view.findViewById(R.id.add_attendance_list_view);

        // Save button at the bottom of the screen
        Button saveButton = view.findViewById(R.id.saveAttendanceButton);
        saveButton.setOnClickListener(v -> saveAttendance());

        // Get course code from the activity intent
        if (getActivity() != null && getActivity().getIntent() != null) {
            courseCode = getActivity().getIntent().getStringExtra("courseCode");
        }

        databaseHelper = DatabaseHelper.getInstance(getActivity());
        studentAttendanceList = new ArrayList<>();

        loadStudents();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // replaces the deprecated setHasOptionsMenu / onOptionsItemSelected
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
                    saveAttendance();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void loadStudents() {
        // Clear previous data
        studentAttendanceList.clear();

        // One row per student of this course; ids 1..N match the rows in the students table
        int studentCount = 0;
        if (courseCode != null) {
            studentCount = databaseHelper.getStudentCount(courseCode);
        }

        for (int i = 1; i <= studentCount; i++) {
            studentAttendanceList.add(new StudentAttendance(String.valueOf(i), "Student " + i, false));
        }

        // Set the adapter
        AddAttendanceAdapter adapter = new AddAttendanceAdapter(getActivity(), studentAttendanceList);
        attendanceListView.setAdapter(adapter);
    }

    // Called when the user taps the Save button (or the toolbar save icon, if shown)
    private void saveAttendance() {
        if (studentAttendanceList == null || studentAttendanceList.isEmpty()) {
            Toast.makeText(getContext(), "No students to save", Toast.LENGTH_SHORT).show();
            return;
        }

        if (courseCode == null) {
            Toast.makeText(getContext(), "Course code missing, cannot save", Toast.LENGTH_LONG).show();
            return;
        }

        // Date on which the attendance is taken: today's date from the device clock
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        databaseHelper.updateAttendance(courseCode, studentAttendanceList, date);
        Toast.makeText(getContext(), "Attendance saved successfully", Toast.LENGTH_SHORT).show();

        goBack();
    }

    /**
     * Navigate back (replaces deprecated Activity.onBackPressed())
     */
    private void goBack() {
        if (getActivity() != null) {
            getActivity().getOnBackPressedDispatcher().onBackPressed();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (getActivity() != null) {
            ((CourseActivity) getActivity()).initToolbar("TITLE");
            ((CourseActivity) getActivity()).setViewHidden(false, R.color.background);
        }
    }
}