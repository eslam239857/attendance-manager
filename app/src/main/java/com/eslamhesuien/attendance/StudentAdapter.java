package com.eslamhesuien.attendance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter for the student list.
 * It takes the list of students and builds one row (item_student.xml) for each of them.
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    /** Small interface so the activity decides what happens when a row is clicked. */
    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }

    private final List<Student> students;
    private final OnStudentClickListener listener;

    public StudentAdapter(List<Student> students, OnStudentClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Build the row layout once for every row the RecyclerView needs.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        final Student student = students.get(position);
        holder.nameTextView.setText(student.getName());
        holder.numberTextView.setText(student.getStudentNumber());
        holder.groupTextView.setText(student.getGroup());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onStudentClick(student);
            }
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    /** Holds the views of one row so findViewById is not called on every scroll. */
    static class StudentViewHolder extends RecyclerView.ViewHolder {

        final TextView nameTextView;
        final TextView numberTextView;
        final TextView groupTextView;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.text_student_name);
            numberTextView = itemView.findViewById(R.id.text_student_number);
            groupTextView = itemView.findViewById(R.id.text_student_group);
        }
    }
}
