package romero.estefania.ideapocket;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class StatsActivity extends AppCompatActivity {

    private TextView tvTodayTime, tvWeekTime, tvAvgDailyTime;
    private TextView tvWeekIdeas, tvAvgIdeasPerDay;
    private TextView tvTotalIdeas, tvTotalMinutes, tvDaysActive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.estadistica);

        tvTodayTime = findViewById(R.id.tvTodayTime);
        tvWeekTime = findViewById(R.id.tvWeekTime);
        tvAvgDailyTime = findViewById(R.id.tvAvgDailyTime);
        tvWeekIdeas = findViewById(R.id.tvWeekIdeas);
        tvAvgIdeasPerDay = findViewById(R.id.tvAvgIdeasPerDay);
        tvTotalIdeas = findViewById(R.id.tvTotalIdeas);
        tvTotalMinutes = findViewById(R.id.tvTotalMinutes);
        tvDaysActive = findViewById(R.id.tvDaysActive);

        setupNavigation();
        loadStats();
    }

    private void setupNavigation() {
        // (Mismo código de navegación que antes)
        View btnHome = findViewById(R.id.btn_home);
        if (btnHome != null) {
            btnHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        View btnHistory = findViewById(R.id.btn_history);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(StatsActivity.this, HistoryActivity.class);
                    startActivity(intent);
                }
            });
        }

        View btnStats = findViewById(R.id.btn_stats);
        if (btnStats != null) {
            btnStats.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(StatsActivity.this, "Ya estás en Estadísticas", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadStats() {
        SharedPreferences prefs = getSharedPreferences("creativity_app", MODE_PRIVATE);
        DecimalFormat df = new DecimalFormat("#.##");

        // 1. ESTADÍSTICAS HOY
        int todayMinutes = prefs.getInt("minutes_today", 0);
        tvTodayTime.setText(todayMinutes + " min");

        // 2. ESTADÍSTICAS TOTALES
        int totalIdeas = prefs.getInt("total_ideas", 0);
        int totalMinutes = prefs.getInt("total_minutes", 0);
        int daysActive = prefs.getInt("days_active", 1);

        tvTotalIdeas.setText(String.valueOf(totalIdeas));
        tvTotalMinutes.setText(totalMinutes + " min");
        tvDaysActive.setText(String.valueOf(daysActive));

        // 3. ESTADÍSTICAS SEMANALES (últimos 7 días)
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        SimpleDateFormat dateOnlyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Para calcular días reales con actividad esta semana
        Set<String> activeDaysThisWeek = new HashSet<>();

        int weekMinutes = 0;
        int weekIdeas = 0;

        // Obtener fecha de inicio de la semana (hace 7 días)
        cal.add(Calendar.DAY_OF_YEAR, -7);
        Date weekStart = cal.getTime();

        // Resetear calendario para hoy
        cal.setTime(new Date());

        // TIEMPO SEMANAL de sesiones
        Set<String> allSessions = prefs.getStringSet("all_sessions", new HashSet<>());
        for (String session : allSessions) {
            try {
                String[] parts = session.split("\\|");
                if (parts.length < 2) continue;

                Date sessionDate = sdf.parse(parts[0]);
                if (sessionDate.after(weekStart)) {
                    int minutes = Integer.parseInt(parts[1]);
                    weekMinutes += minutes;

                    // Agregar día a días activos de la semana
                    String dayKey = dateOnlyFormat.format(sessionDate);
                    activeDaysThisWeek.add(dayKey);
                }
            } catch (Exception ignored) {}
        }

        // IDEAS SEMANALES
        Set<String> allIdeas = prefs.getStringSet("all_ideas", new HashSet<>());
        for (String idea : allIdeas) {
            try {
                String[] parts = idea.split("\\|");
                if (parts.length < 2) continue;

                Date ideaDate = sdf.parse(parts[0]);
                if (ideaDate.after(weekStart)) {
                    weekIdeas++;

                    // Agregar día a días activos de la semana (si no estaba ya)
                    String dayKey = dateOnlyFormat.format(ideaDate);
                    activeDaysThisWeek.add(dayKey);
                }
            } catch (Exception ignored) {}
        }

        // 4. CALCULAR PROMEDIOS CORRECTOS
        int activeDaysCount = activeDaysThisWeek.size();
        if (activeDaysCount == 0) activeDaysCount = 1; // Evitar división por cero

        // Promedio diario de tiempo esta semana (solo días con actividad)
        double avgDailyMinutes = (double) weekMinutes / activeDaysCount;

        // Promedio diario de ideas esta semana (solo días con actividad)
        double avgDailyIdeas = (double) weekIdeas / activeDaysCount;

        // 5. ACTUALIZAR UI
        tvWeekTime.setText(weekMinutes + " min");
        tvWeekIdeas.setText(String.valueOf(weekIdeas));

        // Mostrar promedios
        tvAvgDailyTime.setText(df.format(avgDailyMinutes) + " min/día");
        tvAvgIdeasPerDay.setText(df.format(avgDailyIdeas) + "/día");

        // Opcional: Mostrar también el número de días activos esta semana
        // TextView tvWeekActiveDays = findViewById(R.id.tvWeekActiveDays); // Si tienes este TextView
        // if (tvWeekActiveDays != null) {
        //     tvWeekActiveDays.setText(activeDaysCount + " días activos");
        // }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}
