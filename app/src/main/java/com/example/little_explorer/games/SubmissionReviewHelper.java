package com.example.little_explorer.games;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class SubmissionReviewHelper {

    public static final String COLLECTION_SUBMISSIONS = "scavenger_submissions";
    public static final String COLLECTION_CHILDREN = "children";

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_REJECTED = "rejected";

    public interface SubmissionsCallback {
        void onSuccess(@NonNull QuerySnapshot snapshot);
        void onFailure(@NonNull Exception e);
    }

    public interface ReviewCallback {
        void onSuccess(@NonNull String newStatus, int starsAwarded);
        void onFailure(@NonNull Exception e);
    }

    private final FirebaseFirestore db;

    public SubmissionReviewHelper() {
        this(FirebaseFirestore.getInstance());
    }

    public SubmissionReviewHelper(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    public void fetchPendingSubmissions(@NonNull SubmissionsCallback callback) {
        db.collection(COLLECTION_SUBMISSIONS)
                .whereEqualTo("status", STATUS_PENDING)
                .get()
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onFailure);
    }

    public void reviewSubmission(
            @NonNull String submissionId,
            boolean approve,
            int rewardStars,
            @Nullable String reviewerNote,
            @NonNull ReviewCallback callback
    ) {
        String targetStatus = approve ? STATUS_APPROVED : STATUS_REJECTED;
        DocumentReference submissionRef = db.collection(COLLECTION_SUBMISSIONS).document(submissionId);

        db.runTransaction(transaction -> {
                    DocumentSnapshot submissionSnap = transaction.get(submissionRef);
                    if (!submissionSnap.exists()) {
                        throw new IllegalStateException("Submission not found: " + submissionId);
                    }

                    String currentStatus = submissionSnap.getString("status");
                    if (currentStatus != null && !STATUS_PENDING.equals(currentStatus)) {
                        throw new IllegalStateException("Submission already reviewed (" + currentStatus + ").");
                    }

                    int awarded = 0;
                    if (approve && rewardStars > 0) {
                        String childId = submissionSnap.getString("childId");
                        if (childId == null || childId.trim().isEmpty()) {
                            throw new IllegalStateException("Missing childId on submission.");
                        }
                        DocumentReference childRef = db.collection(COLLECTION_CHILDREN).document(childId);
                        transaction.update(childRef, "stars", FieldValue.increment(rewardStars));
                        awarded = rewardStars;
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("status", targetStatus);
                    updates.put("starsAwarded", awarded);
                    updates.put("reviewedAt", FieldValue.serverTimestamp());
                    if (reviewerNote != null) {
                        updates.put("reviewerNote", reviewerNote);
                    }

                    transaction.update(submissionRef, updates);
                    return awarded;
                }).addOnSuccessListener(awarded -> callback.onSuccess(targetStatus, awarded))
                .addOnFailureListener(callback::onFailure);
    }
}
