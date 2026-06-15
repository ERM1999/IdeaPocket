package romero.estefania.ideapocket;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SecretFeedbackViewerActivity extends AppCompatActivity {

    private TextView tvFeedbackList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secret_feedback);

        tvFeedbackList = findViewById(R.id.tvFeedbackList);

        loadAllFeedback();
    }

    private void loadAllFeedback() {
        SharedPreferences prefs = getSharedPreferences("feedback_storage", MODE_PRIVATE);
        Set<String> allFeedbackSet = prefs.getStringSet("all_feedback", new HashSet<String>());

        if (allFeedbackSet.isEmpty()) {
            tvFeedbackList.setText("📭 No hay feedback todavía");
            return;
        }

        // Convertir a lista y ordenar por fecha (más reciente primero)
        List<String> allFeedback = new ArrayList<>(allFeedbackSet);
        Collections.sort(allFeedback, new Comparator<String>() {
            @Override
            public int compare(String f1, String f2) {
                // Orden descendente (más reciente primero)
                return f2.split("\\|\\|")[0].compareTo(f1.split("\\|\\|")[0]);
            }
        });

        StringBuilder sb = new StringBuilder();
        sb.append("📊 Total feedbacks: ").append(allFeedback.size()).append("\n\n");

        for (String feedback : allFeedback) {
            String[] parts = feedback.split("\\|\\|");
            if (parts.length == 3) {
                String timestamp = parts[0];
                String rating = parts[1];
                String message = parts[2];

                sb.append("📅 ").append(timestamp).append("\n");
                sb.append("⭐ ").append(rating).append("/5\n");
                sb.append("💬 ").append(message).append("\n");
                sb.append("─".repeat(40)).append("\n\n");
            }
        }

        tvFeedbackList.setText(sb.toString());
    }
}