package lk.cmb.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class signup extends AppCompatActivity {

    private EditText editUsername, editEmail, editPassword, editConform_pw;
    private Button btnSubmit;
    private TextView tvLogin;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Firebase Auth and Database
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference(); // Get reference to root

        // Initialize UI elements (using IDs from the corrected activity_signup.xml)
        editUsername = findViewById(R.id.editUsername);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConform_pw = findViewById(R.id.editConform_pw);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvLogin = findViewById(R.id.tvLogin);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        // Make "log in" part clickable
        SpannableString spannable = new SpannableString("Already have an account? Log in");
        ClickableSpan loginClickable = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(signup.this, login.class);
                startActivity(intent);
                finish(); // Finish signup activity to prevent going back
            }
        };

        spannable.setSpan(loginClickable, 23, 30, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // "Log in"
        tvLogin.setText(spannable);
        tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
        tvLogin.setHighlightColor(Color.TRANSPARENT);
    }

    private void registerUser() {
        String username = editUsername.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String confirmPassword = editConform_pw.getText().toString().trim();

        // Input Validation
        if (username.isEmpty()) {
            editUsername.setError("Username is required");
            editUsername.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            editEmail.setError("Email is required");
            editEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editPassword.setError("Password is required");
            editPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            editPassword.setError("Password should be at least 6 characters long");
            editPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            editConform_pw.setError("Confirm Password is required");
            editConform_pw.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            editConform_pw.setError("Passwords do not match");
            editConform_pw.requestFocus();
            return;
        }

        // Create user with email and password using Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // User registration successful in Firebase Auth
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Store additional user data (username and email) in Realtime Database
                                saveUserData(user.getUid(), username, email);
                            }
                            Toast.makeText(signup.this, "Registration Successful.", Toast.LENGTH_SHORT).show();
                            // Redirect to Login screen
                            startActivity(new Intent(signup.this, login.class));
                            finish(); // Finish current activity
                        } else {
                            // If sign in fails, display a message to the user.
                            Toast.makeText(signup.this, "Registration Failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserData(String userId, String username, String email) {
        // Create a HashMap for user data
        Map<String, String> userMap = new HashMap<>();
        userMap.put("username", username);
        userMap.put("email", email);

        // Save data under "users" node with userId as key
        mDatabase.child("users").child(userId).setValue(userMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(signup.this, "User data saved to database.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(signup.this, "Failed to save user data: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}