package com.des1roer.gemrb;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.Locale;

public class SetupActivity extends Activity {

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextView status;
    private ProgressBar bar;
    private long lastUiUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AssetBundle.isInstalled(this)) {
            startGame();
            return;
        }
        buildUi();
        Thread worker = new Thread(this::install, "AssetBundle");
        worker.start();
    }

    private void buildUi() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.BLACK);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics());
        layout.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        status.setGravity(Gravity.CENTER);
        status.setText("Подготовка файлов игры…");
        layout.addView(status);

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = pad / 2;
        layout.addView(bar, params);
        setContentView(layout);
    }

    private void install() {
        try {
            AssetBundle.install(this, (done, total, path) -> {
                long now = System.currentTimeMillis();
                if (now - lastUiUpdate < 100 && done < total) return;
                lastUiUpdate = now;
                main.post(() -> {
                    bar.setProgress(total > 0 ? (int) (done * 1000 / total) : 1000);
                    status.setText(String.format(Locale.ROOT, "Распаковка игры: %d%%\n%.0f из %.0f МБ",
                            total > 0 ? done * 100 / total : 100, done / 1048576.0, total / 1048576.0));
                });
            });
            main.post(this::startGame);
        } catch (Exception e) {
            main.post(() -> status.setText("Не удалось подготовить игру:\n" + e.getMessage()));
        }
    }

    private void startGame() {
        startActivity(new Intent(this, GameActivity.class));
        finish();
    }
}
