package com.example.omkar.android;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText mEmailInput;
    private Button mRecoverButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Link code parameters to your XML layouts
        mEmailInput = findViewById(R.id.emailRecoveryInput);
        mRecoverButton = findViewById(R.id.btnInitiateRecovery);

        // Assignment Requirement: Implement button clicks and input validation
        mRecoverButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndRecover();
            }
        });
    }

    private void validateAndRecover() {
        String email = mEmailInput.getText().toString().trim();

        // 1. Check if the text input box is completely blank
        if (TextUtils.isEmpty(email)) {
            mEmailInput.setError("Email address is required!");
            mEmailInput.requestFocus();
            return;
        }

        // 2. Validate email structure criteria bounds
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mEmailInput.setError("Please enter a valid email structure address!");
            mEmailInput.requestFocus();
            return;
        }

        // Assignment Requirement: Accept email and initiate a simulated password recovery
        Toast.makeText(this, "Simulated recovery loop initiated for: " + email, Toast.LENGTH_LONG).show();

        // Close the screen frame to step back automatically after success execution loop
        finish();
    }
}
