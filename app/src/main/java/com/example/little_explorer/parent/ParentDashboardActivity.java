package com.example.little_explorer.parent;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.gms.tasks.Task;

import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class ParentDashboardActivity extends AppCompatActivity {

    TextView textWelcome, textTotalChildren, textEmpty;
    EditText editTextSearch;
    ListView listViewChildren;

    Button buttonAddChild, buttonProgress;
    Button buttonVerification, buttonReminder, buttonLogout;

    ArrayList<ChildProfile> childList =
            ChildRepository.childList;

    ArrayList<ChildProfile> filteredList =
            new ArrayList<>();

    ChildAdapter childAdapter;

    String[] avatars = {
            "🐱", "🐶", "🐻", "🐰",
            "🦁", "🐼", "🐸", "🦊"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_dashboard);

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            returnToLogin();
            return;
        }

        textWelcome = findViewById(R.id.textWelcome);
        textTotalChildren = findViewById(R.id.textTotalChildren);
        textEmpty = findViewById(R.id.textEmpty);

        editTextSearch = findViewById(R.id.editTextSearch);
        listViewChildren = findViewById(R.id.listViewChildren);

        buttonAddChild = findViewById(R.id.buttonAddChild);
        buttonProgress = findViewById(R.id.buttonProgress);
        buttonVerification = findViewById(R.id.buttonVerification);
        buttonReminder = findViewById(R.id.buttonReminder);
        buttonLogout = findViewById(R.id.buttonLogout);

        Button buttonChildMode =
                findViewById(R.id.buttonChildMode);

        ChildRepository.parentEmail = user.getEmail();

        textWelcome.setText(
                "Welcome, " + ChildRepository.parentEmail);

        childAdapter = new ChildAdapter(this, filteredList);
        listViewChildren.setAdapter(childAdapter);

        buttonChildMode.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this, SelectChildActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });

        buttonAddChild.setOnClickListener(v ->
                showChildDialog(null));

        listViewChildren.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ChildProfile child =
                            filteredList.get(position);

                    showChildOptions(child);
                });

        editTextSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        buttonProgress.setOnClickListener(v ->
                showLearningProgress());

        buttonVerification.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ParentDashboardActivity.this,
                    VerifyChallengesActivity.class
            );

            startActivity(intent);
        });


        buttonReminder.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ParentDashboardActivity.this,
                    LearningReminderActivity.class
            );

            startActivity(intent);
        });

        buttonLogout.setOnClickListener(v ->
                showLogoutDialog());

        refreshList();
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            returnToLogin();
            return;
        }

        if (childAdapter != null) {
            loadChildren();
        }
    }

    // READ CHILD PROFILES
    private void loadChildren() {

        buttonAddChild.setEnabled(false);
        listViewChildren.setEnabled(false);

        ChildRepository.loadChildren()
                .addOnSuccessListener(this, unused -> {

                    buttonAddChild.setEnabled(true);
                    listViewChildren.setEnabled(true);

                    refreshList();

                })
                .addOnFailureListener(this, e -> {

                    buttonAddChild.setEnabled(true);
                    listViewChildren.setEnabled(true);

                    Toast.makeText(this,
                            "Unable to load profiles: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // ADD OR EDIT CHILD PROFILE
    private void showChildDialog(ChildProfile existingChild) {

        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_child_profile, null);

        EditText editChildName =
                dialogView.findViewById(R.id.editChildName);

        EditText editChildAge =
                dialogView.findViewById(R.id.editChildAge);

        Spinner spinnerAvatar =
                dialogView.findViewById(R.id.spinnerAvatar);

        ArrayAdapter<String> avatarAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        avatars);

        avatarAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerAvatar.setAdapter(avatarAdapter);

        if (existingChild != null) {

            editChildName.setText(existingChild.getName());

            editChildAge.setText(
                    String.valueOf(existingChild.getAge()));

            for (int i = 0; i < avatars.length; i++) {

                if (avatars[i].equals(existingChild.getAvatar())) {

                    spinnerAvatar.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existingChild == null
                        ? "Add Child Profile"
                        : "Edit Child Profile")
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String name = editChildName.getText()
                            .toString().trim();

                    String ageText = editChildAge.getText()
                            .toString().trim();

                    String avatar = spinnerAvatar
                            .getSelectedItem().toString();

                    if (name.isEmpty()) {

                        editChildName.setError("Enter child's name");
                        editChildName.requestFocus();
                        return;
                    }

                    if (ageText.isEmpty()) {

                        editChildAge.setError("Enter child's age");
                        editChildAge.requestFocus();
                        return;
                    }

                    int age;

                    try {
                        age = Integer.parseInt(ageText);

                    } catch (NumberFormatException e) {

                        editChildAge.setError("Enter a valid age");
                        return;
                    }

                    if (age < 4 || age > 8) {

                        editChildAge.setError(
                                "Age must be between 4 and 8");

                        editChildAge.requestFocus();
                        return;
                    }

                    Button saveButton = dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE);

                    saveButton.setEnabled(false);
                    saveButton.setText("Saving...");

                    Task<Void> saveTask;

                    if (existingChild == null) {

                        ChildProfile child = new ChildProfile(
                                UUID.randomUUID().toString(),
                                name, age, avatar);

                        saveTask = ChildRepository.addChild(child);

                    } else {

                        saveTask = ChildRepository.updateChild(
                                existingChild.getChildId(),
                                name, age, avatar);
                    }

                    saveTask.addOnSuccessListener(this, unused -> {

                        Toast.makeText(this,
                                existingChild == null
                                        ? "Child profile added"
                                        : "Child profile updated",
                                Toast.LENGTH_SHORT).show();

                        dialog.dismiss();
                        loadChildren();

                    }).addOnFailureListener(this, e -> {

                        saveButton.setEnabled(true);
                        saveButton.setText("Save");

                        Toast.makeText(this,
                                "Unable to save profile: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                });
    }

    // CHILD PROFILE OPTIONS

    private void showChildOptions(ChildProfile child) {

        String[] options = {
                "⭐ View Progress",
                "✏️ Edit Profile",
                "🗑️ Delete Profile"
        };

        new AlertDialog.Builder(this)
                .setTitle(child.getAvatar() + " " + child.getName())
                .setItems(options, (dialog, which) -> {

                    switch (which) {

                        case 0:

                            new AlertDialog.Builder(this)
                                    .setTitle("⭐ Learning Progress")
                                    .setMessage(
                                            child.getAvatar()
                                                    + " " + child.getName()
                                                    + "\n\n⭐ Total Stars: "
                                                    + child.getTotalStars()
                                                    + "\n\n📚 Completed Activities: "
                                                    + child.getCompletedActivities())
                                    .setPositiveButton("Close", null)
                                    .show();

                            break;

                        case 1:

                            showChildDialog(child);
                            break;

                        case 2:

                            deleteChild(child);
                            break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DELETE CHILD PROFILE
    private void deleteChild(ChildProfile child) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Child Profile")
                .setMessage("Are you sure you want to delete "
                        + child.getName() + "'s profile?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    ChildRepository.deleteChild(child.getChildId())
                            .addOnSuccessListener(this, unused -> {

                                if (child.getChildId().equals(
                                        ChildRepository.selectedChildId)) {

                                    ChildRepository.selectedChildId = "";
                                    ChildRepository.selectedChildName = "";
                                }

                                Toast.makeText(this,
                                        "Child profile deleted",
                                        Toast.LENGTH_SHORT).show();

                                loadChildren();

                            })
                            .addOnFailureListener(this, e -> {

                                Toast.makeText(this,
                                        "Unable to delete profile: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DISPLAY AND SEARCH CHILD PROFILES
    private void refreshList() {

        String query = editTextSearch.getText()
                .toString().trim().toLowerCase(Locale.ROOT);

        filteredList.clear();

        for (ChildProfile child : childList) {

            if (child.getName() != null &&
                    child.getName().toLowerCase(Locale.ROOT)
                            .contains(query)) {

                filteredList.add(child);
            }
        }

        childAdapter.notifyDataSetChanged();

        textTotalChildren.setText(
                "👧 Child Profiles: " + childList.size());

        textEmpty.setVisibility(
                filteredList.isEmpty()
                        ? View.VISIBLE
                        : View.GONE);

        listViewChildren.setVisibility(
                filteredList.isEmpty()
                        ? View.GONE
                        : View.VISIBLE);

        // NEW: Resize list according to number of profiles
        updateListViewHeight();
    }

    // NEW: FIX DASHBOARD SCROLLING
    private void updateListViewHeight() {

        ListAdapter adapter = listViewChildren.getAdapter();

        if (adapter == null || adapter.getCount() == 0) {
            return;
        }

        listViewChildren.post(() -> {

            int availableWidth = listViewChildren.getWidth()
                    - listViewChildren.getPaddingLeft()
                    - listViewChildren.getPaddingRight();

            if (availableWidth <= 0) {
                return;
            }

            int totalHeight = 0;

            int widthSpec = View.MeasureSpec.makeMeasureSpec(
                    availableWidth,
                    View.MeasureSpec.EXACTLY);

            for (int i = 0; i < adapter.getCount(); i++) {

                View item = adapter.getView(
                        i, null, listViewChildren);

                ViewGroup.LayoutParams itemParams =
                        item.getLayoutParams();

                int heightSpec;

                if (itemParams != null && itemParams.height > 0) {

                    heightSpec = View.MeasureSpec.makeMeasureSpec(
                            itemParams.height,
                            View.MeasureSpec.EXACTLY);

                } else {

                    heightSpec = View.MeasureSpec.makeMeasureSpec(
                            0, View.MeasureSpec.UNSPECIFIED);
                }

                item.measure(widthSpec, heightSpec);

                totalHeight += item.getMeasuredHeight();
            }

            ViewGroup.LayoutParams params =
                    listViewChildren.getLayoutParams();

            params.height = totalHeight
                    + listViewChildren.getDividerHeight()
                    * Math.max(0, adapter.getCount() - 1)
                    + listViewChildren.getPaddingTop()
                    + listViewChildren.getPaddingBottom();

            listViewChildren.setLayoutParams(params);
        });
    }


    private void showLearningProgress() {

        buttonProgress.setEnabled(false);
        buttonProgress.setText("Loading progress...");

        ChildRepository.loadChildren()
                .addOnSuccessListener(this, unused -> {

                    buttonProgress.setEnabled(true);
                    buttonProgress.setText("⭐ Learning Progress");

                    refreshList();

                    if (childList.isEmpty()) {

                        new AlertDialog.Builder(this)
                                .setTitle("⭐ Learning Progress")
                                .setMessage(
                                        "No child profiles found. "
                                                + "Please add a child profile first.")
                                .setPositiveButton("OK", null)
                                .show();

                        return;
                    }

                    StringBuilder progress = new StringBuilder();

                    progress.append(
                            "Monitor your little explorers' achievements!\n\n");

                    for (ChildProfile child : childList) {

                        progress.append(child.getAvatar())
                                .append(" ")
                                .append(child.getName())
                                .append("\n");

                        progress.append("⭐ Total Stars: ")
                                .append(child.getTotalStars())
                                .append("\n");

                        progress.append("📚 Completed Activities: ")
                                .append(child.getCompletedActivities())
                                .append("\n");

                        progress.append("\n");
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("⭐ Learning Progress")
                            .setMessage(progress.toString().trim())
                            .setPositiveButton("Close", null)
                            .show();

                })
                .addOnFailureListener(this, e -> {

                    buttonProgress.setEnabled(true);
                    buttonProgress.setText("⭐ Learning Progress");

                    Toast.makeText(this,
                            "Unable to load learning progress: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }


    // LOGOUT
    private void showLogoutDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {

                    FirebaseAuth.getInstance().signOut();

                    ChildRepository.clear();

                    returnToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void returnToLogin() {

        Intent intent = new Intent(
                this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
