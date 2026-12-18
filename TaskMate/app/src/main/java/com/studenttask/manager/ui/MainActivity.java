package com.studenttask.manager.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.studenttask.manager.R;
import com.studenttask.manager.data.AssignmentRepository;
import com.studenttask.manager.data.QuoteService;
import com.studenttask.manager.model.Assignment;
import com.studenttask.manager.notify.ReminderScheduler;
import com.studenttask.manager.util.DateUtils;
import com.studenttask.manager.util.ThemePrefs;

import java.util.List;

/** Home dashboard. */
public class MainActivity extends AppCompatActivity {
    private final AssignmentRepository repository = new AssignmentRepository();
    private ListenerRegistration registration;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) Toast.makeText(this, R.string.reminders_off, Toast.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { openLogin(); return; }
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_main);
        toolbar.setOnMenuItemClickListener(this::onMenu);

        String name = user.getDisplayName();
        TextView greeting = findViewById(R.id.textGreeting);
        greeting.setText(getString(R.string.greeting,
                name == null || name.isEmpty() ? getString(R.string.student) : name));

        findViewById(R.id.cardTotal).setOnClickListener(v -> openList(AssignmentListActivity.ALL));
        findViewById(R.id.cardPending).setOnClickListener(v -> openList(Assignment.PENDING));
        findViewById(R.id.cardProgress).setOnClickListener(v -> openList(Assignment.IN_PROGRESS));
        findViewById(R.id.cardCompleted).setOnClickListener(v -> openList(Assignment.COMPLETED));
        findViewById(R.id.cardOverdue).setOnClickListener(v -> openList(AssignmentListActivity.OVERDUE));
        findViewById(R.id.buttonViewAll).setOnClickListener(v -> openList(AssignmentListActivity.ALL));
        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditAssignmentActivity.class)));
        findViewById(R.id.buttonNewQuote).setOnClickListener(v -> loadQuote());

        loadQuote();
        if (state == null && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        registration = repository.listen(new AssignmentRepository.Listener() {
            @Override public void onData(List<Assignment> items) { showStats(items); }
            @Override public void onError(String message) {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registration != null) registration.remove();
    }

    private void showStats(List<Assignment> items) {
        int pending = 0, inProgress = 0, completed = 0, overdue = 0;
        Assignment next = null;
        for (Assignment a : items) {             // already sorted by deadline
            if (a.isCompleted()) completed++;
            else if (Assignment.IN_PROGRESS.equals(a.getStatus())) inProgress++;
            else pending++;
            if (a.isOverdue()) overdue++;
            else if (!a.isCompleted() && next == null) next = a;
            ReminderScheduler.schedule(this, a); // also restores reminders on a new phone
        }
        setText(R.id.countTotal, items.size());
        setText(R.id.countPending, pending);
        setText(R.id.countProgress, inProgress);
        setText(R.id.countCompleted, completed);
        setText(R.id.countOverdue, overdue);

        int percent = items.isEmpty() ? 0 : completed * 100 / items.size();
        ((ProgressBar) findViewById(R.id.progressDone)).setProgress(percent);
        ((TextView) findViewById(R.id.textPercent))
                .setText(getString(R.string.percent_done, percent));
        ((TextView) findViewById(R.id.textNext)).setText(next == null
                ? getString(R.string.nothing_due)
                : next.getTitle() + "\n" + DateUtils.format(next.getDueAt()));
    }

    private void setText(int viewId, int value) {
        ((TextView) findViewById(viewId)).setText(String.valueOf(value));
    }

    private void loadQuote() {
        TextView quote = findViewById(R.id.textQuote);
        quote.setText(R.string.loading);
        QuoteService.fetch(text -> {
            if (isDestroyed()) return;
            quote.setText(text != null ? text : getString(R.string.quote_fallback));
        });
    }

    private boolean onMenu(MenuItem item) {
        if (item.getItemId() == R.id.actionTheme) {
            boolean isDark = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            ThemePrefs.setDark(this, !isDark);
            return true;
        }
        if (item.getItemId() == R.id.actionLogout) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.logout)
                    .setMessage(R.string.logout_confirm)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.logout, (d, w) -> {
                        if (registration != null) registration.remove();
                        ReminderScheduler.cancelAll(this);
                        FirebaseAuth.getInstance().signOut();
                        openLogin();
                    })
                    .show();
            return true;
        }
        return false;
    }

    private void openList(String filter) {
        startActivity(new Intent(this, AssignmentListActivity.class)
                .putExtra(AssignmentListActivity.EXTRA_FILTER, filter));
    }

    private void openLogin() {
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
