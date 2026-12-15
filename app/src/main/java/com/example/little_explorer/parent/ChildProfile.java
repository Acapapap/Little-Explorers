package com.example.little_explorer.parent;

public class ChildProfile {

    private String childId;
    private String name;
    private int age;
    private String avatar;
    private int totalStars;
    private int completedActivities;

    public ChildProfile() {
        // Required for Firebase Firestore later
    }

    public ChildProfile(String childId, String name,
                        int age, String avatar) {

        this.childId = childId;
        this.name = name;
        this.age = age;
        this.avatar = avatar;
        this.totalStars = 0;
        this.completedActivities = 0;
    }

    public String getChildId() {
        return childId;
    }

    public void setChildId(String childId) {
        this.childId = childId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public int getTotalStars() {
        return totalStars;
    }

    public void setTotalStars(int totalStars) {
        this.totalStars = totalStars;
    }

    public int getCompletedActivities() {
        return completedActivities;
    }

    public void setCompletedActivities(
            int completedActivities) {

        this.completedActivities = completedActivities;
    }
}