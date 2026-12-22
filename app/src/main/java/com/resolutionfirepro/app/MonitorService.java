package com.resolutionfirepro.app;

import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class MonitorService extends Service {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean aplicado = false;

    private final Runnable vigia = new Runnable() {
        @Override
        public void run() {
            String appAtual = appEmPrimeiroPlano();
            boolean noJogo = "com.dts.freefireth".equals(appAtual)
                    || "com.dts.freefiremax".equals(appAtual);

            if (noJogo && !aplicado) {
                SharedPreferences prefs =
                        getSharedPreferences("config", MODE_PRIVATE);
                ResolutionManager.aplicar(
                        prefs.getInt("largura", 720),
                        prefs.getInt("altura", 1560),
                        prefs.getInt("densidade", 320));
                aplicado = true;
            } else if (!noJogo && aplicado
                    && appAtual != null
                    && !getPackageName().equals(appAtual)) {
                ResolutionManager.restaurar();
                aplicado = false;
            }
            handler.postDelayed(this, 2000);
        }
    };

    private String appEmPrimeiroPlano() {
        UsageStatsManager manager = (UsageStatsManager)
                getSystemService(Context.USAGE_STATS_SERVICE);
        long agora = System.currentTimeMillis();
        UsageEvents eventos = manager.queryEvents(agora - 10000, agora);
        UsageEvents.Event evento = new UsageEvents.Event();
        String ultimo = null;
        while (eventos.hasNextEvent()) {
            eventos.getNextEvent(evento);
            if (evento.getEventType()
                    == UsageEvents.Event.ACTIVITY_RESUMED) {
                ultimo = evento.getPackageName();
            }
        }
        return ultimo;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        handler.removeCallbacks(vigia);
        handler.post(vigia);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(vigia);
        if (aplicado) ResolutionManager.restaurar();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
