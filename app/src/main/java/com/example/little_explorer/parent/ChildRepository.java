package com.example.little_explorer.parent;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
            throw new IllegalStateException(
                    "Parent is not logged in");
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
                            FirebaseAuth.getInstance()
                                    .getCurrentUser();

                    if (currentUser == null ||
                            !uid.equals(currentUser.getUid())) {

                        throw new IllegalStateException(
                                "Session changed");
                    }

                    ArrayList<ChildProfile> loaded =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            task.getResult().getDocuments()) {

                        ChildProfile child =
                                document.toObject(
                                        ChildProfile.class);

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

    // RECORD LEARNING PROGRESS

    public static Task<Boolean> recordLearningProgress(
            String parentId,
            String childId,
            String lessonId) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            return Tasks.forException(
                    new IllegalStateException(
                            "No active session"));
        }

        if (parentId == null || parentId.isEmpty()
                || childId == null || childId.isEmpty()
                || lessonId == null || lessonId.isEmpty()) {

            return Tasks.forException(
                    new IllegalArgumentException(
                            "Missing learning profile information"));
        }

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        DocumentReference childRef = db
                .collection("parents")
                .document(parentId)
                .collection("children")
                .document(childId);

        return db.runTransaction(transaction -> {

            DocumentSnapshot snapshot =
                    transaction.get(childRef);

            if (!snapshot.exists()) {

                throw new IllegalStateException(
                        "Child profile not found");
            }

            Object savedLessons =
                    snapshot.get("completedLessonIds");

            // Prevent duplicate lesson rewards.

            if (savedLessons instanceof List
                    && ((List<?>) savedLessons)
                    .contains(lessonId)) {

                return false;
            }

            Map<String, Object> updates = new HashMap<>();

            updates.put("totalStars",
                    FieldValue.increment(1));

            updates.put("completedActivities",
                    FieldValue.increment(1));

            updates.put("completedLessonIds",
                    FieldValue.arrayUnion(lessonId));

            transaction.update(childRef, updates);

            return true;
        });
    }

    // NEW: RECORD SHAKE QUIZ REWARD

    public static Task<Void> recordQuizReward(
            String parentId,
            String childId) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            return Tasks.forException(
                    new IllegalStateException(
                            "No active session"));
        }

        if (parentId == null
                || parentId.trim().isEmpty()
                || childId == null
                || childId.trim().isEmpty()) {

            return Tasks.forException(
                    new IllegalArgumentException(
                            "Missing quiz profile information"));
        }

        DocumentReference childRef =
                FirebaseFirestore.getInstance()
                        .collection("parents")
                        .document(parentId)
                        .collection("children")
                        .document(childId);

        Map<String, Object> updates = new HashMap<>();

        // Award 5 overall stars.

        updates.put(
                "totalStars",
                FieldValue.increment(5)
        );

        // Count one successfully answered quiz question.

        updates.put(
                "completedActivities",
                FieldValue.increment(1)
        );

        return childRef.update(updates);
    }

    // CLEAR SESSION

    public static void clear() {

        childList.clear();

        parentEmail = "";
        selectedChildId = "";
        selectedChildName = "";
    }
}
