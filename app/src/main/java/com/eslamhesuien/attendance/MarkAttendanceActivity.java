package com.eslamhesuien.attendance;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Screen 2: marking attendance for one date.
 *
 * The student rows are created in Java inside a ScrollView, each row has a
 * CheckBox for "Present". When the user saves, the records are stored and the
 * result is sent back to MainActivity with Intent extras.
 */
public class MarkAttendanceActivity extends AppCompatActivity {

    // Keys used to send the result back to MainActivity.
    public static final String EXTRA_RESULT_DATE = "extra_result_date";
    public static final String EXTRA_RESULT_PRESENT = "extra_result_present";
    public static final String EXTRA_RESULT_ABSENT = "extra_result_absent";

    private final List<CheckBox> presentCheckBoxes = new ArrayList<>();
    private EditText dateEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        dateEditText = findViewById(R.id.edit_date);
        LinearLayout studentsContainer = findViewById(R.id.container_students);

        // The date is filled with today so the user usually does not type anything.
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        dateEditText.setText(dateFormat.format(new Date()));

        // One row for every student, built from item_attendance_row.xml.
        List<Student> students = AttendanceStore.getStudents();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);

            View row = inflater.inflate(R.layout.item_attendance_row, studentsContainer, false);
            TextView nameTextView = row.findViewById(R.id.text_row_name);
            TextView numberTextView = row.findViewById(R.id.text_row_number);
            CheckBox presentCheckBox = row.findViewById(R.id.check_present);

            nameTextView.setText(student.getName());
            numberTextView.setText(student.getStudentNumber() + " - " + student.getGroup());

            studentsContainer.addView(row);
            presentCheckBoxes.add(presentCheckBox);
        }

        findViewById(R.id.button_save_attendance).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmAndSave();
            }
        });

        findViewById(R.id.button_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    /** Checks the date, then asks the user to confirm with an AlertDialog. */
    private void confirmAndSave() {
        final String date = dateEditText.getText().toString().trim();

        if (!isValidDate(date)) {
            dateEditText.setError(getString(R.string.error_date));
            Toast.makeText(this, R.string.error_date, Toast.LENGTH_LONG).show();
            return;
        }

        int presentCount = 0;
        for (int i = 0; i < presentCheckBoxes.size(); i++) {
            if (presentCheckBoxes.get(i).isChecked()) {
                presentCount++;
            }
        }

        final int present = presentCount;
        final int absent = presentCheckBoxes.size() - presentCount;

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_save_title)
                .setMessage(getString(R.string.dialog_save_message, date, present, absent))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveAttendance(date, present);
                    }
                })
                .show();
    }

    /** Stores one record per student and sends the counts back to MainActivity. */
    private void saveAttendance(String date, int presentCount) {
        List<Student> students = AttendanceStore.getStudents();
        List<AttendanceRecord> newRecords = new ArrayList<>();

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            boolean isPresent = presentCheckBoxes.get(i).isChecked();
            newRecords.add(new AttendanceRecord(date, student.getName(),
                    student.getStudentNumber(), isPresent));
        }

        AttendanceStore.addRecords(newRecords);

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_RESULT_DATE, date);
        resultIntent.putExtra(EXTRA_RESULT_PRESENT, presentCount);
        resultIntent.putExtra(EXTRA_RESULT_ABSENT, students.size() - presentCount);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    /**
     * The date must look like dd/MM/yyyy and must be a real date.
     * setLenient(false) makes the formatter refuse things like 32/13/2026.
     */
    private boolean isValidDate(String text) {
        if (TextUtils.isEmpty(text) || text.length() != 10) {
            return false;
        }
        if (!text.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        format.setLenient(false);
        try {
            format.parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}
