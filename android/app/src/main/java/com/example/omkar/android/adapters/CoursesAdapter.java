package com.example.omkar.android.adapters;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import com.example.omkar.android.R;

import java.util.ArrayList;

/**
 * Created by omkar on 14-Mar-18.
 */

public class CoursesAdapter extends ArrayAdapter<String[]> {

    // TODO: Add colors to course codes
//    private int[] colors ;
//    private int positionColors;

    /**
     * Callback for actions chosen from the per-row popup menu.
     */
    public interface OnCourseActionListener {
        void onOpenCourse(int position);

        void onDeleteCourse(int position);
    }

    private OnCourseActionListener mActionListener;
    // the overflow (popup menu) icon is hidden for lists that cannot be modified, e.g. cloud courses
    private boolean mShowOverflow = true;

    public CoursesAdapter(Activity context, ArrayList<String[]> courseCodeList) {
        super(context, 0, courseCodeList);

//        colors = new int[] {R.color.brown, R.color.pink, R.color.blue, R.color.green, R.color.orange, R.color.purple};
//        positionColors = 0;
    }

    public void setOnCourseActionListener(OnCourseActionListener listener) {
        mActionListener = listener;
    }

    public void setShowOverflow(boolean showOverflow) {
        mShowOverflow = showOverflow;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        View view = convertView;
        if (view == null) {
            // inflate (create an object) a item from item_course and store in view
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_course, parent, false);
        }

        // getting item from array list
        String[] courseInfo = getItem(position);

        // get view from item_course to display course code and name
        TextView courseCodeText = view.findViewById(R.id.courseCodeText);
        TextView courseNameText = view.findViewById(R.id.courseNameText);
        // set text of view
        courseCodeText.setText(courseInfo[0]);
        courseNameText.setText(courseInfo[1]);

        // popup menu (Open / Delete) shown from the overflow icon of this row
        ImageButton overflowButton = view.findViewById(R.id.courseOverflowButton);
        if (overflowButton != null) {
            overflowButton.setVisibility(mShowOverflow ? View.VISIBLE : View.GONE);
            overflowButton.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(getContext(), v);
                popup.getMenuInflater().inflate(R.menu.menu_course_item, popup.getMenu());
                popup.setOnMenuItemClickListener(menuItem -> {
                    if (mActionListener == null) {
                        return false;
                    }
                    int id = menuItem.getItemId();
                    if (id == R.id.action_open) {
                        mActionListener.onOpenCourse(position);
                        return true;
                    } else if (id == R.id.action_delete) {
                        mActionListener.onDeleteCourse(position);
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }

//        courseCodeText.setTextColor(colors[(new Random().nextInt(1000)) % colors.length]);

//        Log.i("Count check", String.valueOf(positionColors % colors.length));
//        positionColors += 1;

        // return item
        return view;
    }
}
