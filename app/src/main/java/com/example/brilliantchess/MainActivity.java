package com.example.brilliantchess;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private final ArrayList<ChessGame> games = new ArrayList<>();
    private ChessGameAdapter adapter;
    private TextView tvStatus;
    private TextView tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = currentUser.getUid();

        tvStatus = findViewById(R.id.tvStatus);
        tvSummary = findViewById(R.id.tvSummary);
        ListView lvGames = findViewById(R.id.lvGames);

        adapter = new ChessGameAdapter(this, games);
        lvGames.setAdapter(adapter);

        Button btnAddGame = findViewById(R.id.btnAddGame);
        btnAddGame.setOnClickListener(v -> startActivity(new Intent(this, GameDetailsActivity.class)));

        lvGames.setOnItemClickListener((parent, view, position, id) -> {
            ChessGame game = games.get(position);
            Intent intent = new Intent(this, GameDetailsActivity.class);
            intent.putExtra("id", game.getId());
            intent.putExtra("opponentName", game.getOpponentName());
            intent.putExtra("myColor", game.getMyColor());
            intent.putExtra("result", game.getResult());
            intent.putExtra("timeControl", game.getTimeControl());
            intent.putExtra("myRating", game.getMyRating());
            intent.putExtra("opponentRating", game.getOpponentRating());
            intent.putExtra("myRatingChange", game.getMyRatingChange());
            intent.putExtra("opponentRatingChange", game.getOpponentRatingChange());
            intent.putExtra("myTitle", game.getMyTitle());
            intent.putExtra("opponentTitle", game.getOpponentTitle());
            startActivity(intent);
        });

        lvGames.setOnItemLongClickListener((parent, view, position, id) -> {
            ChessGame game = games.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Delete Game")
                    .setMessage("Delete game vs \"" + game.getOpponentName() + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteGame(game))
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGames();
    }

    private void loadGames() {
        tvStatus.setText("Loading...");
        db.collection("users").document(uid).collection("games").get()
                .addOnSuccessListener(result -> {
                    games.clear();
                    for (DocumentSnapshot doc : result.getDocuments()) {
                        String opponentName = doc.getString("opponentName");
                        String myColor = doc.getString("myColor");
                        String resultText = doc.getString("result");
                        String timeControl = doc.getString("timeControl");
                        String myTitle = doc.getString("myTitle");
                        String opponentTitle = doc.getString("opponentTitle");

                        ChessGame game = new ChessGame(
                                opponentName != null ? opponentName : "",
                                myColor != null ? myColor : "White",
                                resultText != null ? resultText : "Win",
                                timeControl != null ? timeControl : "",
                                getInt(doc, "myRating"),
                                getInt(doc, "opponentRating"),
                                getInt(doc, "myRatingChange"),
                                getInt(doc, "opponentRatingChange"),
                                myTitle != null ? myTitle : "None",
                                opponentTitle != null ? opponentTitle : "None"
                        );
                        game.setId(doc.getId());
                        games.add(game);
                    }
                    adapter.notifyDataSetChanged();
                    tvStatus.setText("Games: " + games.size());
                    updateSummary();
                })
                .addOnFailureListener(e -> tvStatus.setText("Load failed: " + e.getMessage()));
    }

    private void deleteGame(ChessGame game) {
        db.collection("users").document(uid).collection("games").document(game.getId()).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    loadGames();
                })
                .addOnFailureListener(e -> tvStatus.setText("Delete failed: " + e.getMessage()));
    }

    private int getInt(DocumentSnapshot doc, String field) {
        Long value = doc.getLong(field);
        return value != null ? value.intValue() : 0;
    }

    private void updateSummary() {
        if (games.isEmpty()) {
            tvSummary.setText("No games yet");
            return;
        }
        int totalOppRating = 0;
        int totalChange = 0;
        for (ChessGame g : games) {
            totalOppRating += g.getOpponentRating();
            totalChange += g.getMyRatingChange();
        }
        int avgOpp = totalOppRating / games.size();
        String changeText = totalChange > 0 ? "+" + totalChange : String.valueOf(totalChange);
        tvSummary.setText("Avg Opp: " + avgOpp + " | Total Change: " + changeText);
    }
}