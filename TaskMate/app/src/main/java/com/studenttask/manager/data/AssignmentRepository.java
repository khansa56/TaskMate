package com.studenttask.manager.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.studenttask.manager.model.Assignment;

import java.util.ArrayList;
import java.util.List;

/** All Firestore access lives here, so the screens never build paths themselves. */
public class AssignmentRepository {

    public interface Listener {
        void onData(List<Assignment> items);
        void onError(String message);
    }

    private CollectionReference collection() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) throw new IllegalStateException("Not signed in");
        return FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid()).collection("assignments");
    }

    /** Live updates, ordered by deadline. Works offline from Firestore's cache. */
    public ListenerRegistration listen(Listener listener) {
        return collection().orderBy("dueAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        listener.onError(error == null ? "Unknown error" : error.getMessage());
                        return;
                    }
                    List<Assignment> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        items.add(doc.toObject(Assignment.class));
                    }
                    listener.onData(items);
                });
    }

    public Task<Void> save(Assignment a) {
        DocumentReference ref = a.getId() == null
                ? collection().document()
                : collection().document(a.getId());
        a.setId(ref.getId());
        return ref.set(a);
    }

    public Task<Void> updateStatus(String id, String status) {
        return collection().document(id).update("status", status);
    }

    public Task<Void> delete(String id) {
        return collection().document(id).delete();
    }
}
