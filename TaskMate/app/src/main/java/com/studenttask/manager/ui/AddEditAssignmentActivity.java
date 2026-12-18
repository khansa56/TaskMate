package com.studenttask.manager.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.studenttask.manager.R;
import com.studenttask.manager.data.AssignmentRepository;
import com.studenttask.manager.model.Assignment;
import com.studenttask.manager.notify.ReminderScheduler;
import com.studenttask.manager.util.DateUtils;

import java.util.Calendar;

/** One form for both Add and Edit. */
public class AddEditAssignmentActivity extends AppCompatActivity {
    private static final String ID = "id", TITLE = "title", SUBJECT = "subject",
            DESCRIPTION = "description", PRIORITY = "priority", STATUS = "status",
            DUE = "due", CREATED = "created";

    private final AssignmentRepository repository = new AssignmentRepository();
    private EditText title, subject, description;
    private Spinner priority, status;
    private Button dueButton;
    private long dueAt;

    public static Intent editIntent(Context c, Assignment a) {
        return new Intent(c, AddEditAssignmentActivity.class)
                .putExtra(ID, a.getId())
                .putExtra(TITLE, a.getTitle())
                .putExtra(SUBJECT, a.getSubject())
                .putExtra(DESCRIPTION, a.getDescription())
                .putExtra(PRIORITY, a.getPriority())
                .putExtra(STATUS, a.getStatus())
                .putExtra(DUE, a.getDueAt())
                .putExtra(CREATED, a.getCreatedAt());
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        setContentView(R.layout.activity_add_edit);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        title = findViewById(R.id.inputTitle);
        subject = findViewById(R.id.inputSubject);
        description = findViewById(R.id.inputDescription);
        priority = findViewById(R.id.spinnerPriority);
        status = findViewById(R.id.spinnerStatus);
        dueButton = findViewById(R.id.buttonDue);
        priority.setAdapter(spinnerAdapter(Assignment.PRIORITIES));
        status.setAdapter(spinnerAdapter(Assignment.STATUSES));
        priority.setSelection(1);

        Intent in = getIntent();
        if (in.hasExtra(ID)) {
            toolbar.setTitle(R.string.edit_assignment);
            if (state == null) {     // after rotation Android restores the fields itself
                title.setText(in.getStringExtra(TITLE));
                subject.setText(in.getStringExtra(SUBJECT));
                description.setText(in.getStringExtra(DESCRIPTION));
                priority.setSelection(indexOf(Assignment.PRIORITIES, in.getStringExtra(PRIORITY)));
                status.setSelection(indexOf(Assignment.STATUSES, in.getStringExtra(STATUS)));
            }
            dueAt = in.getLongExtra(DUE, 0);
        }
        if (state != null) dueAt = state.getLong(DUE, dueAt);
        showDue();

        dueButton.setOnClickListener(v -> pickDate());
        findViewById(R.id.buttonSave).setOnClickListener(v -> save());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong(DUE, dueAt);
    }

    private ArrayAdapter<String> spinnerAdapter(String[] values) {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private static int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
        return 0;
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        if (dueAt > 0) cal.setTimeInMillis(dueAt);
        new DatePickerDialog(this, (view, year, month, day) -> {
            cal.set(year, month, day);
            new TimePickerDialog(this, (timeView, hour, minute) -> {
                cal.set(Calendar.HOUR_OF_DAY, hour);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                dueAt = cal.getTimeInMillis();
                showDue();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showDue() {
        dueButton.setText(dueAt == 0 ? getString(R.string.pick_deadline) : DateUtils.format(dueAt));
    }

    private void save() {
        String name = title.getText().toString().trim();
        String course = subject.getText().toString().trim();
        if (name.isEmpty()) { title.setError(getString(R.string.error_required)); return; }
        if (course.isEmpty()) { subject.setError(getString(R.string.error_required)); return; }
        if (dueAt == 0) {
            Toast.makeText(this, R.string.error_deadline, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean editing = getIntent().hasExtra(ID);
        if (!editing && dueAt <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.error_past, Toast.LENGTH_SHORT).show();
            return;
        }
        Assignment a = new Assignment();
        a.setId(getIntent().getStringExtra(ID));
        a.setTitle(name);
        a.setSubject(course);
        a.setDescription(description.getText().toString().trim());
        a.setPriority((String) priority.getSelectedItem());
        a.setStatus((String) status.getSelectedItem());
        a.setDueAt(dueAt);
        a.setCreatedAt(editing
                ? getIntent().getLongExtra(CREATED, 0) : System.currentTimeMillis());

        // Firestore writes to its local cache at once and syncs later, so we do not
        // wait for the server (that would freeze the form while offline).
        Context app = getApplicationContext();
        repository.save(a).addOnFailureListener(e ->
                Toast.makeText(app, e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
        ReminderScheduler.schedule(app, a);
        Toast.makeText(app, R.string.saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
