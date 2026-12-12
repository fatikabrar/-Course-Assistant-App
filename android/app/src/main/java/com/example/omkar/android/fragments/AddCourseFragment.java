package com.example.omkar.android.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.omkar.android.R;
import com.example.omkar.android.helpers.DatabaseHelper;
import com.example.omkar.android.models.Course;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AddCourseFragment extends Fragment {

    private static final String TAG = "AddCourse";

    private TextInputEditText courseNameEdit, courseCodeEdit, studentCountEdit, emailCrEdit, emailTaEdit;

    public AddCourseFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_course, container, false);

        courseNameEdit = view.findViewById(R.id.courseNameEdit);
        courseCodeEdit = view.findViewById(R.id.courseCodeEdit);
        studentCountEdit = view.findViewById(R.id.studentCountEdit);
        emailCrEdit = view.findViewById(R.id.emailCrEdit);
        emailTaEdit = view.findViewById(R.id.emailTaEdit);

        MaterialButton saveButton = view.findViewById(R.id.saveCourseButton);
        saveButton.setOnClickListener(v -> {
            Log.d(TAG, "Save button tapped");
            saveCourse();
        });

        return view;
    }

    private void saveCourse() {
        String name = getText(courseNameEdit);
        String code = getText(courseCodeEdit);
        String countText = getText(studentCountEdit);
        String emailCr = getText(emailCrEdit);
        String emailTa = getText(emailTaEdit);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(code) || TextUtils.isEmpty(countText)) {
            Toast.makeText(requireContext(), "Enter course name, code and student count", Toast.LENGTH_LONG).show();
            return;
        }

        int studentCount;
        try {
            studentCount = Integer.parseInt(countText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Student count must be a number", Toast.LENGTH_LONG).show();
            return;
        }

        if (studentCount <= 0) {
            Toast.makeText(requireContext(), "Student count must be greater than 0", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            DatabaseHelper databaseHelper = DatabaseHelper.getInstance(requireContext());

            // 1) Local save (unchanged)
            Course course = new Course(name,code, studentCount, emailCr, emailTa);
            databaseHelper.insertCourse(course);

            // 2) Cloud save
            saveToFirebase(name,code,  studentCount, emailCr, emailTa);

            Toast.makeText(requireContext(), "Course saved", Toast.LENGTH_SHORT).show();

            courseNameEdit.setText("");
            courseCodeEdit.setText("");
            studentCountEdit.setText("");
            emailCrEdit.setText("");
            emailTaEdit.setText("");
        } catch (Exception e) {
            Log.e(TAG, "Saving course failed", e);
            Toast.makeText(requireContext(), "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveToFirebase(String code, String name, int studentCount,
                                String emailCr, String emailTa) {
        final Context appContext = requireContext().getApplicationContext();

        // Firebase keys can't contain . # $ [ ] /
        String key = code.replaceAll("[.#$\\[\\]/]", "_");

        Map<String, Object> data = new HashMap<>();
        data.put("mCourseCode", code);
        data.put("mCourseName", name);
        data.put("mStudentCount", studentCount);
        data.put("mDayCount", 0);
        data.put("mEmailCr", emailCr);
        data.put("mEmailTa", emailTa);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("courses");
        ref.child(key).setValue(data)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Cloud save OK: " + key);
                    Toast.makeText(appContext, "Cloud save OK", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Cloud save failed", e);
                    Toast.makeText(appContext, "Cloud save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}