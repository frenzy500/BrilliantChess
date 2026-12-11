package com.example.brilliantchess;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class GameDetailsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;

    private TextView tvFormStatus;
    private EditText etOpponentName;
    private EditText etTimeControl;
    private EditText etMyRating;
    private EditText etOpponentRating;
    private EditText etMyRatingChange;
    private EditText etOpponentRatingChange;
    private RadioGroup rgColor;
    private RadioGroup rgResult;
    private RadioGroup rgMyTitle;
    private RadioGroup rgOpponentTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        tvFormStatus = findViewById(R.id.tvFormStatus);
        etOpponentName = findViewById(R.id.etOpponentName);
        etTimeControl = findViewById(R.id.etTimeControl);
        etMyRating = findViewById(R.id.etMyRating);
        etOpponentRating = findViewById(R.id.etOpponentRating);
        etMyRatingChange = findViewById(R.id.etMyRatingChange);
        etOpponentRatingChange = findViewById(R.id.etOpponentRatingChange);
        rgColor = findViewById(R.id.rgColor);
        rgResult = findViewById(R.id.rgResult);
        rgMyTitle = findViewById(R.id.rgMyTitle);
        rgOpponentTitle = findViewById(R.id.rgOpponentTitle);

        Button btnSave = findViewById(R.id.btnSave);
        Button btnBack = findViewById(R.id.btnBack);

        btnSave.setOnClickListener(v -> saveGame());
        btnBack.setOnClickListener(v -> finish());
    }

    private void saveGame() {
        String opponentName = etOpponentName.getText().toString().trim();
        if (opponentName.isEmpty()) {
            etOpponentName.setError("Opponent name is required");
            return;
        }

        String timeControl = etTimeControl.getText().toString().trim();
        if (timeControl.isEmpty()) {
            etTimeControl.setError("Time control is required");
            return;
        }

        Integer myRating = parseIntInRange(etMyRating, 100, 4000);
        if (myRating == null) return;

        Integer opponentRating = parseIntInRange(etOpponentRating, 100, 4000);
        if (opponentRating == null) return;

        Integer myRatingChange = parseIntInRange(etMyRatingChange, -200, 200);
        if (myRatingChange == null) return;

        Integer opponentRatingChange = parseIntInRange(etOpponentRatingChange, -200, 200);
        if (opponentRatingChange == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("opponentName", opponentName);
        data.put("myColor", getCheckedText(rgColor));
        data.put("result", getCheckedText(rgResult));
        data.put("timeControl", timeControl);
        data.put("myRating", myRating);
        data.put("opponentRating", opponentRating);
        data.put("myRatingChange", myRatingChange);
        data.put("opponentRatingChange", opponentRatingChange);
        data.put("myTitle", getCheckedText(rgMyTitle));
        data.put("opponentTitle", getCheckedText(rgOpponentTitle));

        tvFormStatus.setText("Adding...");
        db.collection("users").document(uid).collection("games").add(data)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Game added", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> tvFormStatus.setText("Add failed: " + e.getMessage()));
    }

    private Integer parseIntInRange(EditText et, int min, int max) {
        String text = et.getText().toString().trim();
        if (text.isEmpty()) {
            et.setError("Required");
            return null;
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            et.setError("Invalid number");
            return null;
        }
        if (value < min || value > max) {
            et.setError("Must be between " + min + " and " + max);
            return null;
        }
        return value;
    }

    private String getCheckedText(RadioGroup group) {
        RadioButton rb = findViewById(group.getCheckedRadioButtonId());
        return rb.getText().toString();
    }
}