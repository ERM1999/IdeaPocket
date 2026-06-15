package romero.estefania.ideapocket;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CreativeTimerActivity extends AppCompatActivity {

    // Variables del temporizador
    private CountDownTimer countDownTimer;
    private long elapsedTimeInMillis = 0; // Tiempo transcurrido
    private boolean timerRunning = false;

    // Variables de la sesión
    private long sessionStartTime;
    private List<String> sessionIdeas = new ArrayList<>();

    // Views
    private TextView tvTimer;
    private TextView tvIdeasCount;
    private CardView btnCapture;
    private CardView btnFinish;

    // Para el BottomSheet
    private IdeaCaptureBottomSheet bottomSheet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tiempo_creativo);

        // Inicializar vistas
        tvTimer = findViewById(R.id.tvTimer);
        tvIdeasCount = findViewById(R.id.tvIdeasCount);
        btnCapture = findViewById(R.id.btnCapture);
        btnFinish = findViewById(R.id.btnFinish);

        // Configurar tiempo inicial (00:00)
        updateTimerDisplay();

        // Guardar hora de inicio de sesión
        sessionStartTime = System.currentTimeMillis();

        // ============ BOTÓN CAPTURAR IDEA ============
        btnCapture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showIdeaCaptureBottomSheet();
            }
        });

        // ============ BOTÓN FINALIZAR ============
        btnFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Finalizar inmediatamente sin confirmación
                finishSession();
            }
        });

        // Iniciar temporizador automáticamente
        startTimer();

        Log.d("TimerActivity", "Activity creada - lista para capturar ideas");
    }

    // ============ MÉTODO PARA MOSTRAR BOTTOMSHEET ============
    private void showIdeaCaptureBottomSheet() {
        // Crear y mostrar el BottomSheet
        bottomSheet = new IdeaCaptureBottomSheet();

        // Configurar el listener para recibir la idea
        bottomSheet.setIdeaCaptureListener(new IdeaCaptureBottomSheet.IdeaCaptureListener() {
            @Override
            public void onIdeaCaptured(String ideaText, String tag) {
                // Guardar la idea inmediatamente con su timestamp individual
                saveIndividualIdea(ideaText, tag);

                // Formatear idea con etiqueta si existe
                String ideaWithTag = ideaText;
                if (tag != null && !tag.isEmpty()) {
                    ideaWithTag = ideaText + " [" + tag + "]";
                }

                // Agregar idea a la sesión para el contador
                sessionIdeas.add(ideaWithTag);

                // Actualizar contador en la UI
                tvIdeasCount.setText(String.valueOf(sessionIdeas.size()));

                Log.d("TimerActivity", "Idea capturada: " + ideaWithTag);
                Log.d("TimerActivity", "Ideas en esta sesión: " + sessionIdeas.size());
            }
        });

        // Mostrar el BottomSheet
        bottomSheet.show(getSupportFragmentManager(), "idea_capture_sheet");
    }

    // ============ GUARDAR IDEA INDIVIDUAL CON TIMESTAMP ============
    private void saveIndividualIdea(String ideaText, String tag) {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);

        // Crear timestamp individual para esta idea (CON SEGUNDOS)
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        // Formatear idea con etiqueta si existe
        String ideaWithTag = ideaText;
        if (tag != null && !tag.isEmpty()) {
            ideaWithTag = ideaText + " [" + tag + "]";
        }

        // Guardar idea con su timestamp individual
        String ideaWithTime = timestamp + "|" + ideaWithTag;

        // IMPORTANTE: Obtener Set actual y crear uno nuevo
        Set<String> currentSet = prefs.getStringSet("all_ideas", new HashSet<String>());
        HashSet<String> allIdeas = new HashSet<>(currentSet);

        // Agregar la nueva idea
        allIdeas.add(ideaWithTime);

        // Obtener contadores actuales
        int currentIdeas = prefs.getInt("ideas_today", 0);
        int totalIdeas = prefs.getInt("total_ideas", 0);
        int daysActive = prefs.getInt("days_active", 0);

        // Verificar si es primera actividad del día
        boolean isFirstActivityToday = false;
        int minutesToday = prefs.getInt("minutes_today", 0);
        if (currentIdeas == 0 && minutesToday == 0) {
            isFirstActivityToday = true;
        }

        // Preparar editor
        SharedPreferences.Editor editor = prefs.edit();

        // Guardar datos
        editor.putStringSet("all_ideas", allIdeas);
        editor.putInt("ideas_today", currentIdeas + 1);
        editor.putInt("total_ideas", totalIdeas + 1);

        // Si es primera actividad del día, incrementar días activos
        if (isFirstActivityToday) {
            editor.putInt("days_active", daysActive + 1);
            Log.d("TimerActivity", "Primera actividad del día - días activos: " + (daysActive + 1));
        }

        // Actualizar fecha de hoy si es necesario
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastDate = prefs.getString("last_date", "");
        if (!lastDate.equals(today)) {
            editor.putString("last_date", today);
            Log.d("TimerActivity", "Fecha actualizada a: " + today);
        }

        // GUARDAR INMEDIATAMENTE
        boolean saved = editor.commit(); // commit() guarda inmediatamente

        if (saved) {
            Log.d("TimerActivity", "Idea guardada EXITOSAMENTE: " + ideaWithTime);
            Log.d("TimerActivity", "Ideas hoy actualizado a: " + (currentIdeas + 1));
            Log.d("TimerActivity", "Total ideas en storage: " + allIdeas.size());
        } else {
            Log.e("TimerActivity", "ERROR al guardar idea");
        }
    }

    // ============ MÉTODOS DEL TEMPORIZADOR ============
    private void startTimer() {
        if (!timerRunning) {
            // Usar un valor muy grande para simular tiempo infinito
            countDownTimer = new CountDownTimer(Long.MAX_VALUE, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    elapsedTimeInMillis += 1000; // Sumar 1 segundo al tiempo transcurrido
                    updateTimerDisplay();
                }

                @Override
                public void onFinish() {
                    // Esto nunca debería ejecutarse porque el temporizador es "infinito"
                    timerRunning = false;
                }
            }.start();

            timerRunning = true;
            Log.d("TimerActivity", "Temporizador iniciado");
        }
    }

    private void updateTimerDisplay() {
        int minutes = (int) (elapsedTimeInMillis / 1000) / 60;
        int seconds = (int) (elapsedTimeInMillis / 1000) % 60;

        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted); // Muestra "00:00", "03:15", "25:42", etc.
    }

    // ============ FINALIZAR SESIÓN (GUARDAR TODO) ============
    private void finishSession() {
        // Calcular tiempo total de la sesión
        long sessionEndTime = System.currentTimeMillis();
        long totalSessionTime = sessionEndTime - sessionStartTime;
        int minutesUsed = (int) (totalSessionTime / (1000 * 60));
        if (minutesUsed == 0) minutesUsed = 1; // Mínimo 1 minuto

        Log.d("TimerActivity", "Finalizando sesión - tiempo usado: " + minutesUsed + " min");

        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);

        // Actualizar minutos del día
        int currentMinutes = prefs.getInt("minutes_today", 0);
        int totalMinutes = prefs.getInt("total_minutes", 0);

        // Guardar sesión para estadísticas
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        Set<String> currentSessions = prefs.getStringSet("all_sessions", new HashSet<String>());
        HashSet<String> allSessions = new HashSet<>(currentSessions);
        String sessionData = timestamp + "|" + minutesUsed;
        allSessions.add(sessionData);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("minutes_today", currentMinutes + minutesUsed);
        editor.putInt("total_minutes", totalMinutes + minutesUsed);
        editor.putStringSet("all_sessions", allSessions);
        editor.putString("last_session", timestamp);

        // Si no hubo ideas en esta sesión pero sí tiempo, contar como día activo
        if (sessionIdeas.isEmpty() && minutesUsed > 0) {
            boolean isFirstActivityToday = (currentMinutes == 0 && prefs.getInt("ideas_today", 0) == 0);
            if (isFirstActivityToday) {
                int daysActive = prefs.getInt("days_active", 0);
                editor.putInt("days_active", daysActive + 1);
                Log.d("TimerActivity", "Solo tiempo - días activos incrementado: " + (daysActive + 1));

                // Actualizar fecha de hoy si no está actualizada
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String lastDate = prefs.getString("last_date", "");
                if (!lastDate.equals(today)) {
                    editor.putString("last_date", today);
                }
            }
        }

        // Guardar inmediatamente
        editor.commit();

        Log.d("TimerActivity", "Sesión guardada - minutos hoy: " + (currentMinutes + minutesUsed));
        Log.d("TimerActivity", "Total ideas en esta sesión: " + sessionIdeas.size());

        // Volver al MainActivity
        returnToMainActivity();
    }

    // ============ VOLVER AL MAIN ============
    private void returnToMainActivity() {
        // Detener temporizador si está corriendo
        if (countDownTimer != null) {
            countDownTimer.cancel();
            timerRunning = false;
        }

        // Regresar al MainActivity de manera que se actualice
        Intent intent = new Intent(CreativeTimerActivity.this, MainActivity.class);

        // NO usar CLEAR_TOP o SINGLE_TOP que puedan causar problemas
        // En su lugar, usar NEW_TASK para asegurar que MainActivity se cree de nuevo
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        // Forzar recreación de MainActivity
        intent.putExtra("force_refresh", true);

        startActivity(intent);
        finish();

        // Animación suave
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

        Log.d("TimerActivity", "Volviendo a MainActivity - datos actualizados");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Limpiar recursos del temporizador
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Log.d("TimerActivity", "Activity destruida");
    }
}