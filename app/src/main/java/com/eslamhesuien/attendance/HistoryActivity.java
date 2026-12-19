package com.eslamhesuien.attendance;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * Screen 3: the attendance history.
 *
 * It reads the saved records from AttendanceStore and shows one card per date.
 * Tapping a card opens a dialog with the names of the students who were present
 * and the students who were absent on that date.
 */
public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;
    private TextView headerTextView;
    private TextView emptyTextView;
    private int totalStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // The class size was sent from MainActivity with an Intent extra.
        Intent intent = getIntent();
        totalStudents = intent.getIntExtra(MainActivity.EXTRA_TOTAL_STUDENTS,
                AttendanceStore.getStudents().size());

        headerTextView = findViewById(R.id.text_history_header);
        emptyTextView = findViewById(R.id.text_history_empty);
        historyContainer = findViewById(R.id.container_history);

        Button clearButton = findViewById(R.id.button_clear_history);
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmClearHistory();
            }
        });

        refreshHistory();
    }

    /** Rebuilds the list of date cards from the store. */
    private void refreshHistory() {
        historyContainer.removeAllViews();

        List<String> dates = AttendanceStore.getDates();
        headerTextView.setText(getString(R.string.history_header, totalStudents, dates.size()));

        if (dates.isEmpty()) {
            emptyTextView.setVisibility(View.VISIBLE);
            historyContainer.setVisibility(View.GONE);
            return;
        }

        emptyTextView.setVisibility(View.GONE);
        historyContainer.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < dates.size(); i++) {
            final String date = dates.get(i);
            int present = AttendanceStore.countPresentOn(date);
            int total = AttendanceStore.countRecordsOn(date);

            View row = inflater.inflate(R.layout.item_history_row, historyContainer, false);
            TextView dateTextView = row.findViewById(R.id.text_history_date);
            TextView countsTextView = row.findViewById(R.id.text_history_counts);

            dateTextView.setText(date);
            countsTextView.setText(getString(R.string.history_row_counts, present, total - present));

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showDateDetails(date);
                }
            });

            historyContainer.addView(row);
        }
    }

    /** Dialog with the names for one date. */
    private void showDateDetails(String date) {
        List<AttendanceRecord> records = AttendanceStore.getRecordsForDate(date);

        StringBuilder message = new StringBuilder();
        message.append(getString(R.string.dialog_present_label)).append("\n");
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord record = records.get(i);
            if (record.isPresent()) {
                message.append("- ").append(record.getStudentName()).append("\n");
            }
        }

        message.append("\n").append(getString(R.string.dialog_absent_label)).append("\n");
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord record = records.get(i);
            if (!record.isPresent()) {
                message.append("- ").append(record.getStudentName()).append("\n");
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(date)
                .setMessage(message.toString().trim())
                .setPositiveButton(R.string.close, null)
                .show();
    }

    /** Clearing is not undoable, so it is confirmed first. */
    private void confirmClearHistory() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_clear_title)
                .setMessage(R.string.dialog_clear_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.button_clear_history, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        AttendanceStore.clearRecords();
                        refreshHistory();
                        Toast.makeText(HistoryActivity.this, R.string.toast_cleared_history,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
