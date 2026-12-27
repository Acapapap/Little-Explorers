
package com.example.little_explorer.games;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class SubmissionReviewHelper {

    public static final String COLLECTION_SUBMISSIONS =
            "scavenger_submissions";

    public static final String COLLECTION_CHILDREN = "children";

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_REJECTED = "rejected";

    private static final int FIXED_REWARD_STARS = 10;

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

    // Retrieve only this parent's pending submissions.
    public void fetchPendingSubmissions(
            @NonNull SubmissionsCallback callback) {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || user.isAnonymous()) {
            callback.onFailure(
                    new IllegalStateException(
                            "Parent must be logged in."));
            return;
        }

        db.collection(COLLECTION_SUBMISSIONS)
                .whereEqualTo("parentId", user.getUid())
                .whereEqualTo("status", STATUS_PENDING)
                .get()
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onFailure);
    }

    // Approve or reject a child's scavenger submission.
    public void reviewSubmission(
            @NonNull String submissionId,
            boolean approve,
            int rewardStars,
            @Nullable String reviewerNote,
            @NonNull ReviewCallback callback) {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null || currentUser.isAnonymous()) {
            callback.onFailure(
                    new IllegalStateException(
                            "Parent must be logged in."));
            return;
        }

        String reviewerUid = currentUser.getUid();

        String targetStatus = approve
                ? STATUS_APPROVED
                : STATUS_REJECTED;

        DocumentReference submissionRef = db
                .collection(COLLECTION_SUBMISSIONS)
                .document(submissionId);

        db.runTransaction(transaction -> {

            DocumentSnapshot submissionSnap =
                    transaction.get(submissionRef);

            if (!submissionSnap.exists()) {
                throw new IllegalStateException(
                        "Submission not found: " + submissionId);
            }

            // Verify that this submission belongs to the parent.
            String parentId =
                    submissionSnap.getString("parentId");

            if (parentId == null ||
                    !parentId.equals(reviewerUid)) {
                throw new IllegalStateException(
                        "You are not authorised to review this submission.");
            }

            // Prevent the same submission from being reviewed twice.
            String currentStatus =
                    submissionSnap.getString("status");

            if (!STATUS_PENDING.equals(currentStatus)) {
                throw new IllegalStateException(
                        "Submission has already been reviewed.");
            }

            // Validate the reward saved with the submission.
            Long configuredReward =
                    submissionSnap.getLong("starsReward");

            if (configuredReward == null ||
                    configuredReward != FIXED_REWARD_STARS) {
                throw new IllegalStateException(
                        "Invalid submission reward.");
            }

            int awarded = 0;

            if (approve) {

                String childId =
                        submissionSnap.getString("childId");

                if (childId == null || childId.trim().isEmpty()) {
                    throw new IllegalStateException(
                            "Missing childId on submission.");
                }

                // Correct Firestore path for child profiles.
                DocumentReference childRef = db
                        .collection("parents")
                        .document(parentId)
                        .collection(COLLECTION_CHILDREN)
                        .document(childId);

                // Update the field used by ChildProfile.java.
                transaction.update(
                        childRef,
                        "totalStars",
                        FieldValue.increment(FIXED_REWARD_STARS)
                );

                awarded = FIXED_REWARD_STARS;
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

        }).addOnSuccessListener(awarded ->
                callback.onSuccess(targetStatus, awarded)
        ).addOnFailureListener(callback::onFailure);
    }
}
