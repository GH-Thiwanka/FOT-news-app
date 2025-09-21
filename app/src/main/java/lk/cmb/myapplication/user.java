package lk.cmb.myapplication;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // Import Log for debugging
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class user extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private FirebaseUser currentUser;

    private EditText studentNumberField; // For Username
    private EditText emailField;        // For Email

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference(); // Get root reference

        studentNumberField = findViewById(R.id.studentNumberField); // Initialize username field
        emailField = findViewById(R.id.email);                      // Initialize email field

        loadUserProfile(); // Load user profile data when activity starts

        findViewById(R.id.btnEdit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEditDialog();
            }
        });

        findViewById(R.id.btnSo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSignOutDialog();
            }
        });
    }

    private void loadUserProfile() {
        currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            // Assuming user data is stored under "users" node with uid as key
            mDatabase.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        String username = dataSnapshot.child("username").getValue(String.class);
                        String email = dataSnapshot.child("email").getValue(String.class);
                        String personalStatement = dataSnapshot.child("personalStatement").getValue(String.class);


                        if (username != null) {
                            studentNumberField.setText(username);
                        } else {
                            studentNumberField.setText("N/A");
                        }
                        if (email != null) {
                            emailField.setText(email);
                        } else {
                            emailField.setText("N/A");
                        }
                        // Assuming you also want to load personal statement
                        EditText personalStatementField = findViewById(R.id.personalStatementField);
                        if (personalStatementField != null && personalStatement != null) {
                            personalStatementField.setText(personalStatement);
                        }

                    } else {
                        Toast.makeText(user.this, "User profile data not found.", Toast.LENGTH_SHORT).show();
                        studentNumberField.setText("No Username");
                        emailField.setText("No Email");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("UserProfile", "Failed to load user profile: " + databaseError.getMessage());
                    Toast.makeText(user.this, "Error loading profile.", Toast.LENGTH_SHORT).show();
                    studentNumberField.setText("Error");
                    emailField.setText("Error");
                }
            });
        } else {
            // No user logged in, navigate to login
            Intent intent = new Intent(user.this, login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    private void openEditDialog() {
        final Dialog dialog = new Dialog(user.this);
        dialog.setContentView(R.layout.activity_edit); // Use the edit dialog layout

        // Get references to EditTexts in the dialog
        final EditText editUsername = dialog.findViewById(R.id.username);
        final EditText editEmail = dialog.findViewById(R.id.email);

        // Populate dialog fields with current user data
        editUsername.setText(studentNumberField.getText().toString());
        editEmail.setText(emailField.getText().toString());

        Button okButton = dialog.findViewById(R.id.ok_button);
        Button cancelButton = dialog.findViewById(R.id.cancel_button);

        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String newUsername = editUsername.getText().toString().trim();
                final String newEmail = editEmail.getText().toString().trim();

                if (newUsername.isEmpty() || newEmail.isEmpty()) {
                    Toast.makeText(user.this, "Username and Email cannot be empty.", Toast.LENGTH_SHORT).show();
                    return;
                }

                currentUser = mAuth.getCurrentUser();
                if (currentUser != null) {
                    String userId = currentUser.getUid();
                    DatabaseReference userRef = mDatabase.child("users").child(userId);

                    // Update username in Realtime Database
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("username", newUsername);
                    updates.put("email", newEmail); // Also save email to DB

                    userRef.updateChildren(updates)
                            .addOnSuccessListener(aVoid -> {
                                // Update Firebase Authentication email if it has changed
                                if (!currentUser.getEmail().equalsIgnoreCase(newEmail)) {
                                    currentUser.updateEmail(newEmail)
                                            .addOnSuccessListener(aVoid1 -> {
                                                Toast.makeText(user.this, "Profile updated successfully (including Auth Email).", Toast.LENGTH_SHORT).show();
                                                loadUserProfile(); // Reload profile to update UI
                                                dialog.dismiss();
                                            })
                                            .addOnFailureListener(e -> {
                                                Log.e("UpdateEmail", "Failed to update Auth email: " + e.getMessage());
                                                Toast.makeText(user.this, "Profile updated, but failed to update email in Authentication: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                loadUserProfile();
                                                dialog.dismiss();
                                            });
                                } else {
                                    Toast.makeText(user.this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
                                    loadUserProfile(); // Reload profile to update UI
                                    dialog.dismiss();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e("UpdateProfile", "Failed to update profile in Realtime Database: " + e.getMessage());
                                Toast.makeText(user.this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                dialog.dismiss();
                            });
                } else {
                    Toast.makeText(user.this, "No user logged in.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    // Optionally redirect to login if no user
                    Intent intent = new Intent(user.this, login.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss(); // Close dialog without saving
            }
        });

        dialog.show();
    }

    private void openSignOutDialog() {
        final Dialog signOutDialog = new Dialog(user.this);
        signOutDialog.setContentView(R.layout.activity_signout);

        Button okButton = signOutDialog.findViewById(R.id.ok_button);
        Button cancelButton = signOutDialog.findViewById(R.id.cancel_button);
        TextView messageText = signOutDialog.findViewById(R.id.textViewMessage);
        messageText.setText("Really want to sign out?");

        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mAuth != null) {
                    mAuth.signOut();
                    Toast.makeText(user.this, "Signed out successfully.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(user.this, login.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
                signOutDialog.dismiss();
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signOutDialog.dismiss();
            }
        });

        signOutDialog.show();
    }
}