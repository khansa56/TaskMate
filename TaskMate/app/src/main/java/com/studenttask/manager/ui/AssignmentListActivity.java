package com.studenttask.manager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;
import com.studenttask.manager.R;
import com.studenttask.manager.adapter.AssignmentAdapter;
import com.studenttask.manager.data.AssignmentRepository;
import com.studenttask.manager.model.Assignment;
import com.studenttask.manager.notify.ReminderScheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** RecyclerView list with search, filter, edit, status change and delete. */
public class AssignmentListActivity extends AppCompatActivity implements AssignmentAdapter.Actions {
    public static final String EXTRA_FILTER = "filter";
    public static final String ALL = "All";
    public static final String OVERDUE = "Overdue";

    private final AssignmentRepository repository = new AssignmentRepository();
    private final AssignmentAdapter adapter = new AssignmentAdapter(this);
    private List<Assignment> all = new ArrayList<>();
    private ListenerRegistration registration;
    private String filter = ALL;
    private String query = "";
    private View empty;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        setContentView(R.layout.activity_assignment_list);

        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        RecyclerView list = findViewById(R.id.recycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        empty = findViewById(R.id.textEmpty);

        String requested = state != null ? state.getString(EXTRA_FILTER)
                : getIntent().getStringExtra(EXTRA_FILTER);
        if (requested != null) filter = requested;

        ChipGroup chips = findViewById(R.id.chips);
        chips.check(chipFor(filter));
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            filter = filterFor(ids.get(0));
            render();
        });

        ((EditText) findViewById(R.id.inputSearch)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString().trim().toLowerCase(Locale.getDefault());
                render();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditAssignmentActivity.class)));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(EXTRA_FILTER, filter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        registration = repository.listen(new AssignmentRepository.Listener() {
            @Override public void onData(List<Assignment> items) { all = items; render(); }
            @Override public void onError(String message) { toast(message); }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registration != null) registration.remove();
    }

    private void render() {
        List<Assignment> shown = new ArrayList<>();
        for (Assignment a : all) {
            boolean matchesFilter = ALL.equals(filter)
                    || (OVERDUE.equals(filter) ? a.isOverdue() : filter.equals(a.getStatus()));
            String haystack = (a.getTitle() + " " + a.getSubject()).toLowerCase(Locale.getDefault());
            if (matchesFilter && haystack.contains(query)) shown.add(a);
        }
        adapter.submit(shown);
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private int chipFor(String value) {
        if (Assignment.PENDING.equals(value)) return R.id.chipPending;
        if (Assignment.IN_PROGRESS.equals(value)) return R.id.chipProgress;
        if (Assignment.COMPLETED.equals(value)) return R.id.chipCompleted;
        if (OVERDUE.equals(value)) return R.id.chipOverdue;
        return R.id.chipAll;
    }

    private String filterFor(int chipId) {
        if (chipId == R.id.chipPending) return Assignment.PENDING;
        if (chipId == R.id.chipProgress) return Assignment.IN_PROGRESS;
        if (chipId == R.id.chipCompleted) return Assignment.COMPLETED;
        if (chipId == R.id.chipOverdue) return OVERDUE;
        return ALL;
    }

    @Override
    public void onEdit(Assignment a) {
        startActivity(AddEditAssignmentActivity.editIntent(this, a));
    }

    @Override
    public void onChangeStatus(Assignment a) {
        int current = 0;
        for (int i = 0; i < Assignment.STATUSES.length; i++) {
            if (Assignment.STATUSES[i].equals(a.getStatus())) current = i;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.change_status)
                .setSingleChoiceItems(Assignment.STATUSES, current, (dialog, which) -> {
                    String status = Assignment.STATUSES[which];
                    repository.updateStatus(a.getId(), status)
                            .addOnFailureListener(e -> toast(e.getLocalizedMessage()));
                    a.setStatus(status);
                    ReminderScheduler.schedule(this, a);
                    render();
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public void onDelete(Assignment a) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete)
                .setMessage(getString(R.string.delete_confirm, a.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    repository.delete(a.getId())
                            .addOnFailureListener(e -> toast(e.getLocalizedMessage()));
                    ReminderScheduler.cancel(this, a.getId());
                })
                .show();
    }

    private void toast(String text) {
        Toast.makeText(getApplicationContext(), text, Toast.LENGTH_LONG).show();
    }
}
