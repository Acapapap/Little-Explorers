
package com.example.little_explorer.parent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.auth.LoginActivity;
import com.example.little_explorer.learning.LearningHubActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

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

                    ChildRepository.selectedChildId =
                            child.getChildId();

                    ChildRepository.selectedChildName =
                            child.getName();



                    Intent intent = new Intent(
                            this, LearningHubActivity.class);

                    intent.putExtra("childId",
                            child.getChildId());

                    intent.putExtra("childName",
                            child.getName());

                    com.google.firebase.auth.FirebaseUser currentUser =
                            com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                    String parentUid = (currentUser != null) ? currentUser.getUid() : null;
                    if (parentUid != null) {
                        getSharedPreferences("little_explorer_prefs", MODE_PRIVATE)
                                .edit()
                                .putString("active_parent_id", parentUid)
                                .putString("active_child_id", child.getChildId())
                                .apply();
                    }

                    startActivity(intent);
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
