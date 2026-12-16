package com.ducthang.headshotvip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout root;
    private Button floatBtn;
    private WindowManager.LayoutParams params;
    private View wrapperView;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        buildOverlay();
    }

    private GradientDrawable bg(int color, int stroke, int radius, int width) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setStroke(width, stroke);
        gd.setCornerRadius(radius);
        return gd;
    }

    private void buildOverlay() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(bg(Color.parseColor("#CC000000"), Color.parseColor("#FF0000"), 8, 2));
        root.setPadding(20, 20, 20, 20);

        TextView title = new TextView(this);
        title.setText("ANDROID HEADSHOT VIP");
        title.setTextColor(Color.RED);
        title.setTextSize(16);
        root.addView(title);

        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.VERTICAL);

        RadioButton rbLegit = new RadioButton(this);
        rbLegit.setText("AIM LEGIT");
        rbLegit.setTextColor(Color.WHITE);
        rbLegit.setId(View.generateViewId());
        group.addView(rbLegit);

        RadioButton rbLight = new RadioButton(this);
        rbLight.setText("NHE TAM");
        rbLight.setTextColor(Color.WHITE);
        rbLight.setId(View.generateViewId());
        group.addView(rbLight);

        RadioButton rbNeck = new RadioButton(this);
        rbNeck.setText("AIM CO");
        rbNeck.setTextColor(Color.WHITE);
        rbNeck.setId(View.generateViewId());
        group.addView(rbNeck);

        RadioButton rbOff = new RadioButton(this);
        rbOff.setText("TAT");
        rbOff.setTextColor(Color.WHITE);
        rbOff.setId(View.generateViewId());
        group.addView(rbOff);

        group.setOnCheckedChangeListener((g, checkedId) -> {
            if (checkedId == rbLegit.getId()) {
                ScreenCaptureService.currentMode = ScreenCaptureService.MODE_LEGIT;
            } else if (checkedId == rbLight.getId()) {
                ScreenCaptureService.currentMode = ScreenCaptureService.MODE_LIGHT;
            } else if (checkedId == rbNeck.getId()) {
                ScreenCaptureService.currentMode = ScreenCaptureService.MODE_NECK;
            } else {
                ScreenCaptureService.currentMode = ScreenCaptureService.MODE_OFF;
            }
        });
        root.addView(group);

        TextView lblLegit = new TextView(this);
        lblLegit.setText("Aim Legit: " + ScreenCaptureService.legitPercent + "%");
        lblLegit.setTextColor(Color.RED);
        root.addView(lblLegit);
        SeekBar sbLegit = new SeekBar(this);
        sbLegit.setMax(100);
        sbLegit.setProgress(ScreenCaptureService.legitPercent);
        sbLegit.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                ScreenCaptureService.legitPercent = p;
                lblLegit.setText("Aim Legit: " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sbLegit);

        TextView lblLight = new TextView(this);
        lblLight.setText("Nhe Tam: " + ScreenCaptureService.lightPercent + "%");
        lblLight.setTextColor(Color.RED);
        root.addView(lblLight);
        SeekBar sbLight = new SeekBar(this);
        sbLight.setMax(100);
        sbLight.setProgress(ScreenCaptureService.lightPercent);
        sbLight.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                ScreenCaptureService.lightPercent = p;
                lblLight.setText("Nhe Tam: " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sbLight);

        TextView lblNeck = new TextView(this);
        lblNeck.setText("Aim Co: " + ScreenCaptureService.neckPercent + "%");
        lblNeck.setTextColor(Color.RED);
        root.addView(lblNeck);
        SeekBar sbNeck = new SeekBar(this);
        sbNeck.setMax(100);
        sbNeck.setProgress(ScreenCaptureService.neckPercent);
        sbNeck.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                ScreenCaptureService.neckPercent = p;
                lblNeck.setText("Aim Co: " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sbNeck);

        RadioButton rbBypass = new RadioButton(this);
        rbBypass.setText("BYPASS");
        rbBypass.setTextColor(Color.WHITE);
        rbBypass.setChecked(ScreenCaptureService.bypassEnabled);
        rbBypass.setOnCheckedChangeListener((b, c) -> ScreenCaptureService.bypassEnabled = c);
        root.addView(rbBypass);

        Button hide = new Button(this);
        hide.setText("THU NHO");
        hide.setTextColor(Color.WHITE);
        hide.setBackground(bg(Color.parseColor("#FF0000"), Color.parseColor("#FFFFFF"), 4, 1));
        hide.setOnClickListener(v -> {
            root.setVisibility(View.GONE);
            floatBtn.setVisibility(View.VISIBLE);
        });
        root.addView(hide);

        floatBtn = new Button(this);
        floatBtn.setText("VIP");
        floatBtn.setTextColor(Color.WHITE);
        floatBtn.setBackground(bg(Color.parseColor("#CC000000"), Color.parseColor("#FF0000"), 24, 2));
        floatBtn.setVisibility(View.GONE);
        floatBtn.setOnClickListener(v -> {
            root.setVisibility(View.VISIBLE);
            floatBtn.setVisibility(View.GONE);
        });

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(root);
        wrapper.addView(floatBtn);
        wrapperView = wrapper;

        int flag = (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                flag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 60;
        params.y = 100;

        wm.addView(wrapper, params);

        wrapper.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy;
            float tx, ty;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    ix = params.x; iy = params.y;
                    tx = e.getRawX(); ty = e.getRawY();
                    return true;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = ix + (int)(e.getRawX() - tx);
                    params.y = iy + (int)(e.getRawY() - ty);
                    wm.updateViewLayout(wrapper, params);
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onDestroy() {
        if (wrapperView != null) wm.removeView(wrapperView);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
          }
