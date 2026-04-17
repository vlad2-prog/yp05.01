// НАЧАЛО СКРИНШОТА (Задание 3. Полный обновлённый код)

package ru.elagin.notificationdemo;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class NotificationDemoActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "demo_channel";
    private static final String CHANNEL_NAME = "Demo Channel";
    private static final int NOTIFICATION_ID = 1001;
    private static final int PERMISSION_REQUEST_CODE = 101;

    // Задание 3. Группировка уведомлений
    private static final String GROUP_KEY = "my_notification_group";
    private static final int GROUP_NOTIFICATION_ID_BASE = 3000;

    private NotificationManager mNotificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_demo);

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        createNotificationChannel();
        requestNotificationPermission();
        initButtons();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Channel for demo notifications");
            mNotificationManager.createNotificationChannel(channel);
        }
    }

    private void initButtons() {
        Button simpleButton = findViewById(R.id.simple_notification_button);
        Button actionButton = findViewById(R.id.action_notification_button);
        Button progressButton = findViewById(R.id.progress_notification_button);
        Button bigTextButton = findViewById(R.id.big_text_notification_button);
        Button bigPictureButton = findViewById(R.id.big_picture_notification_button);
        Button periodicButton = findViewById(R.id.periodic_notification_button);
        Button stopPeriodicButton = findViewById(R.id.stop_periodic_button);
        Button groupButton = findViewById(R.id.group_notification_button);
        Button cancelButton = findViewById(R.id.cancel_notification_button);

        simpleButton.setOnClickListener(v -> showSimpleNotification());
        actionButton.setOnClickListener(v -> showActionNotification());
        progressButton.setOnClickListener(v -> showProgressNotification());
        bigTextButton.setOnClickListener(v -> showBigTextNotification());
        bigPictureButton.setOnClickListener(v -> showBigPictureNotification());
        periodicButton.setOnClickListener(v -> startPeriodicNotifications());
        stopPeriodicButton.setOnClickListener(v -> stopPeriodicNotifications());
        groupButton.setOnClickListener(v -> showGroupedNotifications());
        cancelButton.setOnClickListener(v -> mNotificationManager.cancel(NOTIFICATION_ID));
    }

    private void showSimpleNotification() {
        if (!hasNotificationPermission()) return;

        Intent intent = new Intent(this, NotificationDemoActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Simple Notification")
                .setContentText("This is a simple notification example")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showActionNotification() {
        if (!hasNotificationPermission()) return;

        Intent okIntent = new Intent(this, NotificationDemoActivity.class);
        okIntent.putExtra("action", "OK");
        PendingIntent okPendingIntent = PendingIntent.getActivity(
                this, 1, okIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent cancelIntent = new Intent(this, NotificationDemoActivity.class);
        cancelIntent.putExtra("action", "CANCEL");
        PendingIntent cancelPendingIntent = PendingIntent.getActivity(
                this, 2, cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Notification with Actions")
                .setContentText("Choose an action")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .addAction(android.R.drawable.ic_menu_edit, "OK", okPendingIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressNotification() {
        if (!hasNotificationPermission()) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("File Download")
                .setContentText("Downloading...")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, 0, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());

        new Handler().postDelayed(() -> updateProgress(30), 1000);
        new Handler().postDelayed(() -> updateProgress(60), 2000);
        new Handler().postDelayed(() -> {
            updateProgress(100);
            showProgressComplete();
        }, 3000);
    }

    private void updateProgress(int progress) {
        if (!hasNotificationPermission()) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("File Download")
                .setContentText("Downloaded " + progress + "%")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, progress, false);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressComplete() {
        if (!hasNotificationPermission()) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Download Complete")
                .setContentText("File successfully downloaded")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setProgress(0, 0, false)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigTextNotification() {
        if (!hasNotificationPermission()) return;

        String longText = "This is a very long notification text. " +
                "A normal notification shows only the first line, " +
                "but with BigTextStyle you can show the entire text. " +
                "The user can expand the notification to see the full content.";

        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle()
                .bigText(longText)
                .setBigContentTitle("Big Notification")
                .setSummaryText("Additional info");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Big Text Notification")
                .setContentText(longText.substring(0, 50) + "...")
                .setStyle(bigTextStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigPictureNotification() {
        if (!hasNotificationPermission()) return;

        Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), android.R.drawable.ic_menu_gallery);
        Bitmap bigPicture = BitmapFactory.decodeResource(getResources(), android.R.drawable.ic_menu_camera);

        Intent intent = new Intent(this, NotificationDemoActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 3, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle()
                .bigPicture(bigPicture)
                .bigLargeIcon(largeIcon)
                .setSummaryText("Text below image");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Notification with Image")
                .setContentText("Tap to expand")
                .setStyle(bigPictureStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        mNotificationManager.notify(NOTIFICATION_ID + 1, builder.build());
    }

    private void startPeriodicNotifications() {
        PeriodicWorkRequest periodicWorkRequest = new PeriodicWorkRequest.Builder(
                NotificationWorker.class,
                15, TimeUnit.MINUTES
        )
                .addTag("periodic_notification_tag")
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "periodic_notification_work",
                ExistingPeriodicWorkPolicy.KEEP,
                periodicWorkRequest
        );
    }

    private void stopPeriodicNotifications() {
        WorkManager.getInstance(this).cancelUniqueWork("periodic_notification_work");
    }
    // ============ ЗАДАНИЕ 3. ГРУППИРОВКА УВЕДОМЛЕНИЙ ============

    private void showGroupedNotifications() {
        if (!hasNotificationPermission()) return;

        // Сводное уведомление (группа)
        NotificationCompat.Builder summaryBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Notification Group")
                .setContentText("You have 3 new messages")
                .setGroup(GROUP_KEY)
                .setGroupSummary(true);

        // Уведомление 1
        NotificationCompat.Builder notification1 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Message 1")
                .setContentText("Hello! This is first message")
                .setGroup(GROUP_KEY);

        // Уведомление 2
        NotificationCompat.Builder notification2 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Message 2")
                .setContentText("Second message for you")
                .setGroup(GROUP_KEY);

        // Уведомление 3
        NotificationCompat.Builder notification3 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Message 3")
                .setContentText("Third message in group")
                .setGroup(GROUP_KEY);

        // Отправляем все уведомления
        mNotificationManager.notify(GROUP_NOTIFICATION_ID_BASE + 1, notification1.build());
        mNotificationManager.notify(GROUP_NOTIFICATION_ID_BASE + 2, notification2.build());
        mNotificationManager.notify(GROUP_NOTIFICATION_ID_BASE + 3, notification3.build());
        mNotificationManager.notify(GROUP_NOTIFICATION_ID_BASE, summaryBuilder.build());
    }

    // ============ КОНЕЦ ЗАДАНИЯ 3 ============

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }
}

// КОНЕЦ СКРИНШОТА (Задание 3. Полный обновлённый код)