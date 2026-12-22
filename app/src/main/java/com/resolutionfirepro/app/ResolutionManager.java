package com.resolutionfirepro.app;

import android.content.pm.PackageManager;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

public class ResolutionManager {

    public static boolean shizukuDisponivel() {
        try {
            return Shizuku.pingBinder();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean temPermissao() {
        try {
            return Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Exception e) {
            return false;
        }
    }

    public static void pedirPermissao(int codigo) {
        Shizuku.requestPermission(codigo);
    }

    private static void executar(String comando) {
        new Thread(() -> {
            try {
                Method metodo = Shizuku.class.getDeclaredMethod(
                        "newProcess", String[].class,
                        String[].class, String.class);
                metodo.setAccessible(true);
                Process processo = (Process) metodo.invoke(null,
                        (Object) new String[]{"sh", "-c", comando},
                        null, null);
                processo.waitFor();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void aplicar(int largura, int altura, int densidade) {
        executar("wm size " + largura + "x" + altura
                + " && wm density " + densidade);
    }

    public static void restaurar() {
        executar("wm size reset && wm density reset");
    }
}
