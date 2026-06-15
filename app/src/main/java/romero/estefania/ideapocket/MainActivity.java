package romero.estefania.ideapocket;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    // Contadores principales
    private TextView ideasCount;
    private TextView timeCount;

    // Tarjeta de idea reciente
    private TextView tvRecentIdeaText;
    private TextView tvRecentIdeaTime;
    private TextView tvRecentIdeaDot;
    private TextView tvRecentIdeaTag;
    private CardView cardRecentIdea;

    // Variables para el sistema secreto
    private int secretTapCount = 0;
    private long lastTapTime = 0;
    private static final int REQUIRED_TAPS = 5;
    private static final long MAX_TAP_INTERVAL = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); //Carga el diseño desde res/layout/activity_main.xml

        // Inicializar TextViews de estadísticas
        //busca en el XML los elementos con esos IDs
        ideasCount = findViewById(R.id.ideasCount);
        timeCount = findViewById(R.id.timeCount);

        // Inicializar Views para idea reciente
        //Estas líneas conectan el código Java con los elementos visuales del diseño XML
        tvRecentIdeaText = findViewById(R.id.tvRecentIdeaText);
        tvRecentIdeaTime = findViewById(R.id.tvRecentIdeaTime);
        tvRecentIdeaDot = findViewById(R.id.tvRecentIdeaDot);
        tvRecentIdeaTag = findViewById(R.id.tvRecentIdeaTag);
        cardRecentIdea = findViewById(R.id.cardRecentIdea);

        // Inicializar botón de feedback
        View btnFeedback = findViewById(R.id.btnFeedback);

        // Verificar si es nuevo día
        checkAndResetDaily();

        // Actualizar contadores con datos REALES
        updateCounters();

        // Actualizar idea más reciente
        updateRecentIdea();

        // ============ CONFIGURAR SISTEMA SECRETO ============
        setupSecretTapSystem();

        // ============ CONFIGURAR NAVEGACIÓN ============

        // 1. CardView principal -> Tiempo Creativo
        CardView cardView = findViewById(R.id.cardView);
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            //Cuando el usuario toque este botón, cámbiame a la pantalla del temporizador creativo."
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, CreativeTimerActivity.class);
                startActivity(intent);
            }
        });

        // 2. CardView de Ideas -> Historial
        CardView ideasCard = findViewById(R.id.ideasCard);
        ideasCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        // 3. CardView de Tiempo -> Estadísticas
        CardView timeCard = findViewById(R.id.timeCard);
        timeCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, StatsActivity.class);
                startActivity(intent);
            }
        });

        // 4. Card de idea reciente -> Historial
        if (cardRecentIdea != null) {
            cardRecentIdea.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                    startActivity(intent);
                }
            });
        }

        // 5. Botón de Feedback
        if (btnFeedback != null) {
            btnFeedback.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity.this, FeedbackActivity.class);
                    startActivity(intent);
                }
            });
        }

        // 6. Barra de navegación inferior
        // Botón Inicio (ya estamos aquí)
        View btnHome = findViewById(R.id.btn_home);
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Actualizar la pantalla actual
                updateCounters();
                updateRecentIdea();
            }
        });

        // Botón Historial
        View btnHistory = findViewById(R.id.btn_history);
        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        // Botón Stats
        View btnStats = findViewById(R.id.btn_stats);
        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, StatsActivity.class);
                startActivity(intent);
            }
        });
    }

    // ============ SISTEMA SECRETO SIMPLE ============
    private void setupSecretTapSystem() {
        // Buscar el TextView que dice "Idea"
        TextView ideaTextView = findTextViewByText("Idea");

        if (ideaTextView != null) {
            // Configurar listener para detectar toques
            ideaTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handleSecretTap();
                }
            });

            // Hacerlo clickable
            ideaTextView.setClickable(true);
            ideaTextView.setFocusable(true);
        }
    }

    private TextView findTextViewByText(String textToFind) {
        // Buscar en todo el layout
        View rootView = getWindow().getDecorView().findViewById(android.R.id.content);
        return findTextViewRecursive((ViewGroup) rootView, textToFind);
    }

    private TextView findTextViewRecursive(ViewGroup viewGroup, String textToFind) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);

            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                if (textToFind.equals(tv.getText().toString())) {
                    return tv;
                }
            }

            if (child instanceof ViewGroup) {
                TextView found = findTextViewRecursive((ViewGroup) child, textToFind);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void handleSecretTap() {
        long currentTime = System.currentTimeMillis();

        // Si pasó más de 1 segundo desde el último toque, reiniciar
        if (currentTime - lastTapTime > MAX_TAP_INTERVAL) {
            secretTapCount = 1;
        } else {
            secretTapCount++;
        }

        lastTapTime = currentTime;

        // Si llegamos a 5 toques seguidos
        if (secretTapCount == REQUIRED_TAPS) {
            secretTapCount = 0; // Reiniciar contador

            // Abrir la actividad secreta
            openSecretFeedbackViewer();
        }
    }

    private void openSecretFeedbackViewer() {
        try {
            Intent intent = new Intent(MainActivity.this, SecretFeedbackViewerActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            // Si hay error, no hacer nada (sistema secreto)
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar cuando vuelvas a esta pantalla
        Log.d("MainActivity", "onResume - actualizando datos");

        // Verificar si es nuevo día
        checkAndResetDaily();

        // Actualizar contadores
        updateCounters();

        // Actualizar idea más reciente
        updateRecentIdea();

        // DEBUG: Mostrar estado actual
        debugCheckStorage();
    }

    private void checkAndResetDaily() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        String lastDate = prefs.getString("last_date", "");
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (!lastDate.equals(today)) {
            Log.d("MainActivity", "Nuevo día detectado: " + today);

            // Es un nuevo día, reiniciar contadores diarios
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("last_date", today);

            // Sumar el día de ayer a los totales antes de reiniciar
            int yesterdayIdeas = prefs.getInt("ideas_today", 0);
            int yesterdayMinutes = prefs.getInt("minutes_today", 0);
            int totalIdeas = prefs.getInt("total_ideas", 0);
            int totalMinutes = prefs.getInt("total_minutes", 0);

            editor.putInt("total_ideas", totalIdeas + yesterdayIdeas);
            editor.putInt("total_minutes", totalMinutes + yesterdayMinutes);

            // Solo contar como día activo si ayer hubo actividad
            if (yesterdayIdeas > 0 || yesterdayMinutes > 0) {
                int daysActive = prefs.getInt("days_active", 0);
                editor.putInt("days_active", daysActive + 1);
                Log.d("MainActivity", "Día activo incrementado: " + (daysActive + 1));
            }

            // Reiniciar contadores diarios
            editor.putInt("ideas_today", 0);
            editor.putInt("minutes_today", 0);

            editor.apply();
            Log.d("MainActivity", "Contadores reiniciados para nuevo día");
        }
    }

    private void updateCounters() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);

        // Obtener el valor almacenado
        int todayIdeas = prefs.getInt("ideas_today", 0);
        int totalMinutes = prefs.getInt("minutes_today", 0);

        // VERIFICACIÓN EXTRA: Contar ideas de hoy REALES para asegurar que el contador es correcto
        int realIdeasToday = countRealIdeasToday();

        // Si hay discrepancia, corregir el contador
        if (todayIdeas != realIdeasToday) {
            Log.w("MainActivity", "Discrepancia encontrada: ideas_today=" + todayIdeas + ", reales=" + realIdeasToday);
            todayIdeas = realIdeasToday;

            // Corregir en SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("ideas_today", realIdeasToday);
            editor.apply();
        }

        Log.d("MainActivity", "updateCounters: ideas=" + todayIdeas + ", minutos=" + totalMinutes);

        // Actualizar UI
        if (ideasCount != null && timeCount != null) {
            ideasCount.setText(String.valueOf(todayIdeas));
            timeCount.setText(String.valueOf(totalMinutes));
        }
    }

    // MÉTODO NUEVO: Contar ideas REALES de hoy
    private int countRealIdeasToday() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        Set<String> allIdeasSet = prefs.getStringSet("all_ideas", new HashSet<String>());
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        int count = 0;
        for (String idea : allIdeasSet) {
            // Extraer la fecha de la idea (primeros 10 caracteres: "yyyy-MM-dd")
            if (idea.length() >= 10) {
                String ideaDate = idea.substring(0, 10);
                if (ideaDate.equals(today)) {
                    count++;
                }
            }
        }
        return count;
    }

    private void updateRecentIdea() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        Set<String> allIdeasSet = prefs.getStringSet("all_ideas", new HashSet<String>());

        Log.d("MainActivity", "updateRecentIdea: total ideas en storage=" + allIdeasSet.size());

        if (allIdeasSet.isEmpty()) {
            // No hay ideas, ocultar la card
            if (cardRecentIdea != null) {
                cardRecentIdea.setVisibility(View.GONE);
                Log.d("MainActivity", "No hay ideas, ocultando card");
            }
            return;
        }

        // Mostrar la card
        if (cardRecentIdea != null) {
            cardRecentIdea.setVisibility(View.VISIBLE);
        }

        // Convertir a lista y ordenar por timestamp (más reciente primero)
        List<String> allIdeas = new ArrayList<>(allIdeasSet);
        Collections.sort(allIdeas, new Comparator<String>() {
            @Override
            public int compare(String idea1, String idea2) {
                try {
                    String time1 = idea1.split("\\|")[0];
                    String time2 = idea2.split("\\|")[0];
                    return time2.compareTo(time1); // Orden descendente
                } catch (Exception e) {
                    return 0;
                }
            }
        });

        // Tomar la idea más reciente (primera en la lista ordenada)
        if (!allIdeas.isEmpty()) {
            String mostRecentIdea = allIdeas.get(0);
            Log.d("MainActivity", "Idea más reciente encontrada: " + mostRecentIdea);

            // Parsear la idea
            String[] parts = mostRecentIdea.split("\\|", 2);
            String timestamp = parts.length > 0 ? parts[0] : "";
            String ideaWithTag = parts.length > 1 ? parts[1] : mostRecentIdea;

            // Separar idea y etiqueta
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

            // Formatear timestamp para mostrar
            String displayTime = formatTimestampForDisplay(timestamp);

            // Actualizar UI
            if (tvRecentIdeaText != null) {
                tvRecentIdeaText.setText(ideaText);
            }

            if (tvRecentIdeaTime != null) {
                tvRecentIdeaTime.setText(displayTime);
            }

            if (tvRecentIdeaTag != null) {
                if (!tag.isEmpty()) {
                    tvRecentIdeaTag.setText(tag);
                    tvRecentIdeaTag.setVisibility(View.VISIBLE);
                    if (tvRecentIdeaDot != null) {
                        tvRecentIdeaDot.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvRecentIdeaTag.setVisibility(View.GONE);
                    if (tvRecentIdeaDot != null) {
                        tvRecentIdeaDot.setVisibility(View.GONE);
                    }
                }
            }
        }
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

    // Método de depuración para ver qué hay guardado
    private void debugCheckStorage() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        Set<String> allIdeasSet = prefs.getStringSet("all_ideas", new HashSet<String>());
        int todayIdeas = prefs.getInt("ideas_today", 0);
        int totalMinutes = prefs.getInt("minutes_today", 0);
        String lastDate = prefs.getString("last_date", "");

        Log.d("MainActivity", "=== DEBUG STORAGE ===");
        Log.d("MainActivity", "Fecha última: " + lastDate);
        Log.d("MainActivity", "ideas_today (almacenado): " + todayIdeas);
        Log.d("MainActivity", "ideas_today (reales contadas): " + countRealIdeasToday());
        Log.d("MainActivity", "Minutos hoy: " + totalMinutes);
        Log.d("MainActivity", "Total ideas guardadas: " + allIdeasSet.size());

        // Contar ideas de hoy
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int ideasTodayCount = 0;
        for (String idea : allIdeasSet) {
            if (idea.length() >= 10) {
                String ideaDate = idea.substring(0, 10);
                if (ideaDate.equals(today)) {
                    ideasTodayCount++;
                }
            }
        }
        Log.d("MainActivity", "Ideas de hoy encontradas: " + ideasTodayCount);

        Log.d("MainActivity", "=== FIN DEBUG ===");
    }
}