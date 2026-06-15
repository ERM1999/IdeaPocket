package romero.estefania.ideapocket;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout containerIdeas;
    private TextView tvTotalIdeas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        containerIdeas = findViewById(R.id.historyContainer);
        tvTotalIdeas = findViewById(R.id.tvTotalIdeas);

        setupNavigation();
        loadHistory();
    }

    private void setupNavigation() {
        View btnHome = findViewById(R.id.btn_home);
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        View btnHistory = findViewById(R.id.btn_history);
        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ya estamos en Historial
            }
        });

        View btnStats = findViewById(R.id.btn_stats);
        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HistoryActivity.this, StatsActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        Set<String> allIdeasSet = prefs.getStringSet("all_ideas", new HashSet<String>());

        int totalIdeas = allIdeasSet.size();
        tvTotalIdeas.setText(String.valueOf(totalIdeas));

        containerIdeas.removeAllViews();

        if (allIdeasSet.isEmpty()) {
            showEmptyState();
        } else {
            String[] ideasArray = allIdeasSet.toArray(new String[0]);

            java.util.Arrays.sort(ideasArray, (a, b) -> {
                try {
                    String timeA = a.split("\\|")[0];
                    String timeB = b.split("\\|")[0];
                    return timeB.compareTo(timeA);
                } catch (Exception e) {
                    return 0;
                }
            });

            for (String ideaData : ideasArray) {
                addIdeaCard(ideaData);
            }
        }
    }

    private void addIdeaCard(String ideaData) {
        String[] parts = ideaData.split("\\|", 2);
        String timestamp = parts.length > 0 ? parts[0] : "";
        String ideaWithTag = parts.length > 1 ? parts[1] : ideaData;

        String ideaText = ideaWithTag;
        String tag = "";

        if (ideaWithTag.contains(" [")) {
            int startIndex = ideaWithTag.indexOf(" [");
            int endIndex = ideaWithTag.indexOf("]");
            if (endIndex > startIndex + 2) {
                ideaText = ideaWithTag.substring(0, startIndex);
                tag = ideaWithTag.substring(startIndex + 2, endIndex);
            }
        }

        final String finalIdeaText = ideaText;
        final String finalIdeaData = ideaData;
        final String finalTag = tag;

        String displayTime = formatTimestampForDisplay(timestamp);

        CardView cardView = new CardView(this);
        cardView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        cardView.setCardBackgroundColor(getResources().getColor(R.color.card_background));
        cardView.setRadius(16f);
        cardView.setCardElevation(4f);
        cardView.setUseCompatPadding(true);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        cardView.setLayoutParams(cardParams);

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        TextView tvIdeaText = new TextView(this);
        tvIdeaText.setText(finalIdeaText);
        tvIdeaText.setTextColor(getResources().getColor(R.color.blanco));
        tvIdeaText.setTextSize(16f);
        tvIdeaText.setLineSpacing(dpToPx(4), 1f);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.setMargins(0, 0, 0, dpToPx(12));
        tvIdeaText.setLayoutParams(textParams);

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(View.TEXT_ALIGNMENT_GRAVITY);

        TextView tvTime = new TextView(this);
        tvTime.setText(displayTime);
        tvTime.setTextColor(getResources().getColor(R.color.blue_light));
        tvTime.setTextSize(13f);
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        timeParams.setMargins(0, 0, dpToPx(12), 0);
        tvTime.setLayoutParams(timeParams);

        bottomRow.addView(tvTime);

        if (!finalTag.isEmpty()) {
            TextView tvDot = new TextView(this);
            tvDot.setText("•");
            tvDot.setTextColor(getResources().getColor(R.color.accent_orange));
            tvDot.setTextSize(14f);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            dotParams.setMargins(0, 0, dpToPx(12), 0);
            tvDot.setLayoutParams(dotParams);

            TextView tvTag = new TextView(this);
            tvTag.setText(finalTag);
            tvTag.setTextColor(getResources().getColor(R.color.blanco));
            tvTag.setTextSize(12f);
            tvTag.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4));
            tvTag.setBackgroundColor(getResources().getColor(R.color.accent_orange));
            tvTag.setElevation(dpToPx(2));

            bottomRow.addView(tvDot);
            bottomRow.addView(tvTag);
        }

        cardContent.addView(tvIdeaText);
        cardContent.addView(bottomRow);
        cardView.addView(cardContent);

        cardView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showDeleteConfirmationDialog(finalIdeaData, finalIdeaText);
                return true;
            }
        });

        containerIdeas.addView(cardView);
    }

    private void showDeleteConfirmationDialog(final String ideaData, String ideaTitle) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar idea");
        builder.setMessage("¿Eliminar esta idea?\n\n\"" +
                (ideaTitle.length() > 50 ? ideaTitle.substring(0, 47) + "..." : ideaTitle) + "\"");

        builder.setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteIdea(ideaData);
            }
        });

        builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deleteIdea(String ideaData) {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        Set<String> allIdeasSet = new HashSet<>(prefs.getStringSet("all_ideas", new HashSet<String>()));

        if (allIdeasSet.remove(ideaData)) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putStringSet("all_ideas", allIdeasSet);

            int totalIdeas = prefs.getInt("total_ideas", 0);
            if (totalIdeas > 0) {
                editor.putInt("total_ideas", totalIdeas - 1);
            }

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            String ideaDate = "";

            if (ideaData.length() >= 10) {
                ideaDate = ideaData.substring(0, 10);
            }

            if (ideaDate.equals(today)) {
                int todayIdeas = prefs.getInt("ideas_today", 0);
                if (todayIdeas > 0) {
                    editor.putInt("ideas_today", todayIdeas - 1);
                }
            }

            editor.apply();
            loadHistory();
            Toast.makeText(this, "Idea eliminada", Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private String formatTimestampForDisplay(String timestamp) {
        try {
            SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = originalFormat.parse(timestamp);

            Date now = new Date();
            long diff = now.getTime() - date.getTime();
            long diffMinutes = diff / (60 * 1000);
            long diffHours = diff / (60 * 60 * 1000);
            long diffDays = diff / (24 * 60 * 60 * 1000);

            if (diffMinutes < 1) {
                return "Ahora mismo";
            } else if (diffMinutes < 60) {
                return "Hace " + diffMinutes + " min";
            } else if (diffHours < 24) {
                return "Hace " + diffHours + " horas";
            } else if (diffDays == 1) {
                return "Ayer";
            } else if (diffDays < 7) {
                return "Hace " + diffDays + " días";
            } else {
                SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());
                return displayFormat.format(date);
            }
        } catch (Exception e) {
            return timestamp;
        }
    }

    private void showEmptyState() {
        TextView emptyText = new TextView(this);
        emptyText.setText("Aún no hay ideas en tu historial.\n¡Comienza tu primer tiempo creativo!");
        emptyText.setTextColor(getResources().getColor(R.color.text_secondary));
        emptyText.setTextSize(16f);
        emptyText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        emptyText.setPadding(dpToPx(32), dpToPx(64), dpToPx(32), dpToPx(64));

        containerIdeas.addView(emptyText);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }
}