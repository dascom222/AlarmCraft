package com.example.alarmcraft;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    
    private TimePicker timePicker;
    private Button setAlarmButton;
    private Button cancelAlarmButton;
    private AlarmManager alarmManager;
    private PendingIntent pendingIntent;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupAlarmManager();
        setupListeners();
    }
    
    private void initializeViews() {
        timePicker = findViewById(R.id.timePicker);
        setAlarmButton = findViewById(R.id.setAlarmButton);
        cancelAlarmButton = findViewById(R.id.cancelAlarmButton);
        
        // Устанавливаем 24-часовой формат
        timePicker.setIs24HourView(true);
    }
    
    private void setupAlarmManager() {
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
    }
    
    private void setupListeners() {
        setAlarmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setAlarm();
            }
        });
        
        cancelAlarmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelAlarm();
            }
        });
    }
    
    private void setAlarm() {
        // Получаем выбранное время
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        
        // Создаем Calendar с текущей датой и выбранным временем
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        
        // Если выбранное время уже прошло сегодня, устанавливаем на завтра
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        // Создаем Intent для BroadcastReceiver
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.setAction("ALARM_ACTION");
        intent.putExtra("message", "Пора просыпаться!");
        
        // Создаем PendingIntent
        pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Устанавливаем будильник
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            calendar.getTimeInMillis(),
            pendingIntent
        );
        
        // Показываем сообщение
        String timeText = String.format("Будильник установлен на %02d:%02d", hour, minute);
        Toast.makeText(this, timeText, Toast.LENGTH_LONG).show();
    }
    
    private void cancelAlarm() {
        if (pendingIntent != null) {
            // Создаем Intent, идентичный тому, который использовался при установке
            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.setAction("ALARM_ACTION");
            
            PendingIntent cancelIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            
            // Отменяем будильник
            alarmManager.cancel(cancelIntent);
            pendingIntent = null;
            
            Toast.makeText(this, "Будильник отменен", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Нет активных будильников", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Очищаем ресурсы
        if (pendingIntent != null) {
            pendingIntent.cancel();
        }
    }
}