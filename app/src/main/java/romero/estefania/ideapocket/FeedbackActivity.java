package romero.estefania.ideapocket;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class FeedbackActivity extends AppCompatActivity {

    private EditText etFeedback;
    private RatingBar ratingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        etFeedback = findViewById(R.id.etFeedback);
        ratingBar = findViewById(R.id.ratingBar);
        Button btnSend = findViewById(R.id.btnSend);
        Button btnCancel = findViewById(R.id.btnCancel);

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFeedbackLocally();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveFeedbackLocally() {
        String feedback = etFeedback.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (feedback.isEmpty()) {
            etFeedback.setError("Escribe tu feedback");
            return;
        }

        // Crear timestamp
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());

        // Formatear feedback
        String feedbackEntry = timestamp + "||" + rating + "||" + feedback;

        // Guardar en SharedPreferences
        SharedPreferences prefs = getSharedPreferences("feedback_storage", MODE_PRIVATE);
        Set<String> allFeedback = new HashSet<>(prefs.getStringSet("all_feedback", new HashSet<String>()));
        allFeedback.add(feedbackEntry);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putStringSet("all_feedback", allFeedback);
        editor.putInt("unread_feedback_count", allFeedback.size()); // Contador
        editor.apply();

        // Confirmación simple
        Toast.makeText(this, "¡Gracias por tu feedback!", Toast.LENGTH_SHORT).show();
        finish();
    }
}