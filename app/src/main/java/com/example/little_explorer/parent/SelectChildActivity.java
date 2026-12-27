package com.example.little_explorer.parent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.auth.LoginActivity;
import com.example.little_explorer.learning.LearningHubActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.little_explorer.linking.ParentDeviceLinkActivity;

public class SelectChildActivity extends AppCompatActivity {

    ListView listSelectChildren;
    TextView textNoChildren;
    Button buttonParentArea;

    ChildAdapter childAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_child);

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            returnToLogin();
            return;
        }

        // NEW: Prevent accidental exit or return to login
        getOnBackPressedDispatcher().addCallback(
                this, new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        showExitDialog();
                    }
                });

        ChildRepository.parentEmail = user.getEmail();

        listSelectChildren =
                findViewById(R.id.listSelectChildren);

        textNoChildren =
                findViewById(R.id.textNoChildren);

        buttonParentArea =
                findViewById(R.id.buttonParentArea);

        childAdapter = new ChildAdapter(
                this, ChildRepository.childList);

        listSelectChildren.setAdapter(childAdapter);

        listSelectChildren.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ChildProfile child =
                            ChildRepository.childList.get(position);

                    new AlertDialog.Builder(this)
                            .setTitle("How would you like to play?")
                            .setMessage("Choose how your little explorer will start learning!")
                            .setPositiveButton("Play on This Device",
                                    (dialog, which) -> openLearningHub(child))
                            .setNeutralButton("Link Another Device", (dialog, which) -> {

                                Intent intent = new Intent(
                                        SelectChildActivity.this,
                                        ParentDeviceLinkActivity.class
                                );

                                intent.putExtra("childId", child.getChildId());
                                intent.putExtra("childName", child.getName());

                                startActivity(intent);
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                            .show();

                });

        buttonParentArea.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this, ParentPinActivity.class);

            startActivity(intent);
        });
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

    private void openLearningHub(ChildProfile child) {

        ChildRepository.selectedChildId = child.getChildId();
        ChildRepository.selectedChildName = child.getName();

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            returnToLogin();
            return;
        }

        String parentUid = currentUser.getUid();

        getSharedPreferences("little_explorer_prefs", MODE_PRIVATE)
                .edit()
                .putString("active_parent_id", parentUid)
                .putString("active_child_id", child.getChildId())
                .apply();

        Intent intent = new Intent(
                this, LearningHubActivity.class);

        intent.putExtra("childId", child.getChildId());
        intent.putExtra("childName", child.getName());

        startActivity(intent);
    }

    private void loadChildren() {

        listSelectChildren.setEnabled(false);
        listSelectChildren.setVisibility(View.GONE);

        textNoChildren.setText("Loading child profiles...");
        textNoChildren.setVisibility(View.VISIBLE);

        ChildRepository.loadChildren()
                .addOnSuccessListener(this, unused -> {

                    childAdapter.notifyDataSetChanged();

                    boolean isEmpty =
                            ChildRepository.childList.isEmpty();

                    listSelectChildren.setEnabled(true);

                    listSelectChildren.setVisibility(
                            isEmpty ? View.GONE : View.VISIBLE);

                    textNoChildren.setText(
                            "No child profiles found. Please ask your parent to add a profile.");

                    textNoChildren.setVisibility(
                            isEmpty ? View.VISIBLE : View.GONE);

                })
                .addOnFailureListener(this, e -> {

                    textNoChildren.setText(
                            "Unable to load child profiles.");

                    textNoChildren.setVisibility(View.VISIBLE);

                    Toast.makeText(this,
                            "Unable to load profiles: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // NEW: Exit confirmation without logging out
    private void showExitDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Exit Little Explorers?")
                .setMessage("Are you sure you want to exit the application? Your account will remain signed in.")
                .setPositiveButton("Exit", (dialog, which) -> {

                    // Move app to background without signing out
                    moveTaskToBack(true);

                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    private void returnToLogin() {

        ChildRepository.clear();

        Intent intent = new Intent(
                this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
