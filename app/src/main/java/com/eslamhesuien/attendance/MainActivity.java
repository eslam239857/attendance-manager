package com.eslamhesuien.attendance;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Screen 1: the list of students.
 *
 * From here the user can open the marking screen or the history screen.
 * Both are opened with an explicit Intent (the class name is written in the code).
 */
public class MainActivity extends AppCompatActivity {

    // Keys used to move data between activities with Intent extras.
    public static final String EXTRA_TOTAL_STUDENTS = "extra_total_students";

    private static final int REQUEST_MARK_ATTENDANCE = 1;

    private TextView summaryTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_student_list);

        summaryTextView = findViewById(R.id.text_summary);

        // The RecyclerView is filled by the adapter below.
        RecyclerView recyclerView = findViewById(R.id.recycler_students);
        // The LayoutManager is set here in Java, not in the XML file.
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Student> students = AttendanceStore.getStudents();
        StudentAdapter adapter = new StudentAdapter(students, new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onStudentClick(Student student) {
                showStudentDetails(student);
            }
        });
        recyclerView.setAdapter(adapter);

        Button takeAttendanceButton = findViewById(R.id.button_take_attendance);
        takeAttendanceButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, MarkAttendanceActivity.class);
                // Pass the class size to the next screen with an extra.
                intent.putExtra(EXTRA_TOTAL_STUDENTS, AttendanceStore.getStudents().size());
                startActivityForResult(intent, REQUEST_MARK_ATTENDANCE);
            }
        });

        Button historyButton = findViewById(R.id.button_history);
        historyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                intent.putExtra(EXTRA_TOTAL_STUDENTS, AttendanceStore.getStudents().size());
                startActivity(intent);
            }
        });

        updateSummary();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // The marking screen sends the result back here.
        if (requestCode == REQUEST_MARK_ATTENDANCE && resultCode == RESULT_OK && data != null) {
            String date = data.getStringExtra(MarkAttendanceActivity.EXTRA_RESULT_DATE);
            int present = data.getIntExtra(MarkAttendanceActivity.EXTRA_RESULT_PRESENT, 0);
            int absent = data.getIntExtra(MarkAttendanceActivity.EXTRA_RESULT_ABSENT, 0);

            Toast.makeText(this,
                    getString(R.string.toast_attendance_saved, date, present, absent),
                    Toast.LENGTH_LONG).show();
            updateSummary();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Keeps the summary correct after coming back from the history screen.
        updateSummary();
    }

    /** Shows how many students and how many entries are stored right now. */
    private void updateSummary() {
        int studentCount = AttendanceStore.getStudents().size();
        int recordCount = AttendanceStore.getRecords().size();

        if (recordCount == 0) {
            summaryTextView.setText(getString(R.string.summary_loaded_no_date, studentCount));
        } else {
            summaryTextView.setText(getString(R.string.summary_loaded,
                    studentCount, recordCount, AttendanceStore.getLastDate()));
        }
    }

    /** Dialog with the student data and how often this student attended. */
    private void showStudentDetails(final Student student) {
        int present = AttendanceStore.countPresentForStudent(student.getStudentNumber());
        int total = AttendanceStore.countRecordsForStudent(student.getStudentNumber());

        String message = getString(R.string.student_details_message,
                student.getName(), student.getStudentNumber(), student.getGroup(), present, total);

        new AlertDialog.Builder(this)
                .setTitle(R.string.student_details_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }
}
