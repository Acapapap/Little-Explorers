package com.example.little_explorer.games;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SubmissionStorage {
    private static final String PREF_NAME = "scavenger_submissions_pref";
    private static final String KEY_ITEMS = "submissions_json";

    private final SharedPreferences prefs;

    public SubmissionStorage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public List<ScavengerSubmission> getAll() {
        List<ScavengerSubmission> list = new ArrayList<>();
        String raw = prefs.getString(KEY_ITEMS, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                list.add(new ScavengerSubmission(
                        obj.optString("id"),
                        obj.optString("challengeTitle"),
                        obj.optString("photoUri"),
                        obj.optString("status", ScavengerSubmission.STATUS_PENDING),
                        obj.optLong("submittedAt", 0L),
                        obj.optInt("starsAwarded", 0)
                ));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void addSubmission(ScavengerSubmission submission) {
        List<ScavengerSubmission> list = getAll();
        list.add(0, submission);
        saveAll(list);
    }

    public void updateStatus(String id, String newStatus, int starsAwarded) {
        List<ScavengerSubmission> list = getAll();
        for (ScavengerSubmission item : list) {
            if (item.getId().equals(id)) {
                item.setStatus(newStatus);
                item.setStarsAwarded(starsAwarded);
                break;
            }
        }
        saveAll(list);
    }

    private void saveAll(List<ScavengerSubmission> list) {
        JSONArray array = new JSONArray();
        for (ScavengerSubmission item : list) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", item.getId());
                obj.put("challengeTitle", item.getChallengeTitle());
                obj.put("photoUri", item.getPhotoUri());
                obj.put("status", item.getStatus());
                obj.put("submittedAt", item.getSubmittedAt());
                obj.put("starsAwarded", item.getStarsAwarded());
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply();
    }
}