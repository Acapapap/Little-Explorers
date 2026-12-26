package com.example.little_explorer.games;

public class ScavengerSubmission {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    private String id;
    private String challengeTitle;
    private String photoUri;
    private String status;
    private long submittedAt;
    private int starsAwarded;

    public ScavengerSubmission(String id, String challengeTitle, String photoUri,
                               String status, long submittedAt, int starsAwarded) {
        this.id = id;
        this.challengeTitle = challengeTitle;
        this.photoUri = photoUri;
        this.status = status;
        this.submittedAt = submittedAt;
        this.starsAwarded = starsAwarded;
    }

    public String getId() {
        return id;
    }

    public String getChallengeTitle() {
        return challengeTitle;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public String getStatus() {
        return status;
    }

    public long getSubmittedAt() {
        return submittedAt;
    }

    public int getStarsAwarded() {
        return starsAwarded;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setStarsAwarded(int starsAwarded) {
        this.starsAwarded = starsAwarded;
    }
}