
package com.example.little_explorer.parent;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ChildRepository {

    public static final ArrayList<ChildProfile> childList =
            new ArrayList<>();

    public static String parentEmail = "";
    public static String selectedChildId = "";
    public static String selectedChildName = "";

    private static CollectionReference getChildrenCollection() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            throw new IllegalStateException("Parent is not logged in");
        }

        return FirebaseFirestore.getInstance()
                .collection("parents")
                .document(user.getUid())
                .collection("children");
    }

    // READ
    public static Task<Void> loadChildren() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return Tasks.forException(
                    new IllegalStateException("Please log in"));
        }

        String uid = user.getUid();

        return getChildrenCollection()
                .get()
                .continueWith(task -> {

                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }

                    FirebaseUser currentUser =
                            FirebaseAuth.getInstance().getCurrentUser();

                    if (currentUser == null ||
                            !uid.equals(currentUser.getUid())) {
                        throw new IllegalStateException("Session changed");
                    }

                    ArrayList<ChildProfile> loaded =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            task.getResult().getDocuments()) {

                        ChildProfile child =
                                document.toObject(ChildProfile.class);

                        if (child != null) {
                            child.setChildId(document.getId());
                            loaded.add(child);
                        }
                    }

                    childList.clear();
                    childList.addAll(loaded);

                    return null;
                });
    }

    // CREATE
    public static Task<Void> addChild(ChildProfile child) {

        return getChildrenCollection()
                .document(child.getChildId())
                .set(child);
    }

    // UPDATE
    public static Task<Void> updateChild(
            String childId, String name,
            int age, String avatar) {

        Map<String, Object> updates = new HashMap<>();

        updates.put("name", name);
        updates.put("age", age);
        updates.put("avatar", avatar);

        return getChildrenCollection()
                .document(childId)
                .update(updates);
    }

    // DELETE
    public static Task<Void> deleteChild(String childId) {

        return getChildrenCollection()
                .document(childId)
                .delete();
    }

    public static void clear() {

        childList.clear();

        parentEmail = "";
        selectedChildId = "";
        selectedChildName = "";
    }
}
