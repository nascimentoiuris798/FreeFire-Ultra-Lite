package com.freefire.ultralite;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import rikka.shizuku.Shizuku;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private static final int REQ = 701;
    private TextView status, log;
    private final String[] packages = {"com.dts.freefireth", "com.dts.freefiremax"};
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(28,32,28,24); root.setBackgroundColor(Color.rgb(12,18,28));
        TextView title = new TextView(this); title.setText("FREEFIRE  ULTRA LITE"); title.setTextColor(Color.WHITE); title.setTextSize(24); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub = new TextView(this); sub.setText("Otimização auxiliar • Android + Shizuku"); sub.setTextColor(Color.LTGRAY); sub.setGravity(Gravity.CENTER); sub.setPadding(0,8,0,24); root.addView(sub);
        status = new TextView(this); status.setTextColor(Color.YELLOW); root.addView(status);
        addButton(root,"Conectar / solicitar Shizuku", this::connect);
        addButton(root,"Ativar modo desempenho — Free Fire", () -> apply("com.dts.freefireth", "performance"));
        addButton(root,"Ativar modo desempenho — Free Fire MAX", () -> apply("com.dts.freefiremax", "performance"));
        addButton(root,"Restaurar modo padrão (ambos)", this::restore);
        TextView note = new TextView(this); note.setText("O modo desempenho depende do suporte do fabricante/Android. Nenhuma textura ou arquivo interno do jogo é alterado."); note.setTextColor(Color.LTGRAY); note.setPadding(0,18,0,12); root.addView(note);
        log = new TextView(this); log.setTextColor(Color.WHITE); log.setTextSize(13); root.addView(log);
        setContentView(root); refresh();
    }
    private void addButton(LinearLayout root,String label,Runnable action) { Button b=new Button(this); b.setText(label); b.setOnClickListener(v->action.run()); root.addView(b); }
    private void refresh() { status.setText(Shizuku.pingBinder() ? (Shizuku.checkSelfPermission()==android.content.pm.PackageManager.PERMISSION_GRANTED ? "Shizuku conectado e autorizado" : "Shizuku conectado — autorização necessária") : "Shizuku não conectado"); }
    private void connect() {
        if (!Shizuku.pingBinder()) { status.setText("Abra o Shizuku e inicie o serviço primeiro."); return; }
        if (Shizuku.checkSelfPermission()==android.content.pm.PackageManager.PERMISSION_GRANTED) { refresh(); return; }
        Shizuku.requestPermission(REQ);
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults) { super.onRequestPermissionsResult(requestCode,permissions,grantResults); refresh(); }
    private void apply(String pkg,String mode) { runShell("cmd game mode " + mode + " " + pkg); }
    private void restore() { runShell("cmd game mode standard com.dts.freefireth; cmd game mode standard com.dts.freefiremax"); }
    private void runShell(String command) {
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission()!=android.content.pm.PackageManager.PERMISSION_GRANTED) { status.setText("Conecte e autorize o Shizuku antes."); return; }
        new Thread(() -> { String result; try {
            Process p=Shizuku.newProcess(new String[]{"sh","-c",command},null,null);
            BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream())); StringBuilder out=new StringBuilder(); String line; while((line=r.readLine())!=null) out.append(line).append('\n');
            BufferedReader e=new BufferedReader(new InputStreamReader(p.getErrorStream())); while((line=e.readLine())!=null) out.append(line).append('\n'); int code=p.waitFor(); result="Código: "+code+"\n"+out;
        } catch(Exception ex) { result="Falha: "+ex.getMessage(); }
        final String msg=result; runOnUiThread(()->log.setText(msg)); }).start();
    }
}
