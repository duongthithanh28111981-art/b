package com.ducthang.headshotvip;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.nio.ByteBuffer;

public class ScreenCaptureService extends Service {
    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private int width, height, dpi;
    private Handler handler = new Handler(Looper.getMainLooper());

    public static int currentMode = 0;
    public static final int MODE_OFF = 0;
    public static final int MODE_LEGIT = 1;
    public static final int MODE_LIGHT = 2;
    public static final int MODE_NECK = 3;

    public static int legitPercent = 90;
    public static int lightPercent = 90;
    public static int neckPercent = 70;
    public static boolean bypassEnabled = true;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int resultCode = intent.getIntExtra("resultCode", 0);
        Intent data = intent.getParcelableExtra("data");

        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        width = dm.widthPixels;
        height = dm.heightPixels;
        dpi = dm.densityDpi;

        MediaProjectionManager mpm =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        projection = mpm.getMediaProjection(resultCode, data);

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        virtualDisplay = projection.createVirtualDisplay("HeadshotVIP",
                width, height, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(), null, handler);

        startCaptureLoop();
        return START_STICKY;
    }

    private void startCaptureLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (bypassEnabled && !Bypass.isSafe()) {
                    handler.postDelayed(this, 2000);
                    return;
                }
                captureOnce();
                handler.postDelayed(this, 40);
            }
        }, 40);
    }

    private void captureOnce() {
        if (imageReader == null) return;
        Image image = imageReader.acquireLatestImage();
        if (image == null) return;

        int w = image.getWidth();
        int h = image.getHeight();
        Image.Plane[] planes = image.getPlanes();
        ByteBuffer buffer = planes[0].getBuffer();
        int pixelStride = planes[0].getPixelStride();
        int rowStride = planes[0].getRowStride();

        int centerX = w / 2;
        int centerY = h / 2;
        int searchRadius = 180;
        int targetX = -1, targetY = -1;
        int bestDist = Integer.MAX_VALUE;

        for (int y = centerY - searchRadius; y < centerY + searchRadius; y += 2) {
            for (int x = centerX - searchRadius; x < centerX + searchRadius; x += 2) {
                int offset = y * rowStride + x * pixelStride;
                if (offset + 3 >= buffer.limit()) continue;
                int r = buffer.get(offset) & 0xFF;
                int g = buffer.get(offset + 1) & 0xFF;
                int b = buffer.get(offset + 2) & 0xFF;
                if (r > 180 && g < 90 && b < 90) {
                    int dx = x - centerX;
                    int dy = y - centerY;
                    int dist = dx * dx + dy * dy;
                    if (dist < bestDist) {
                        bestDist = dist;
                        targetX = x;
                        targetY = y;
                    }
                }
            }
        }

        image.close();

        if (currentMode == MODE_OFF) return;
        if (targetX == -1 || targetY == -1) return;
        if (AimAccessibilityService.instance == null) return;

        int dx = targetX - centerX;
        int dy = targetY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        int deadzone = 12;
        if (distance < deadzone) return;

        float percent = 0.5f;
        if (currentMode == MODE_LEGIT) {
            percent = legitPercent / 100.0f;
        } else if (currentMode == MODE_LIGHT) {
            percent = lightPercent / 100.0f;
        } else if (currentMode == MODE_NECK) {
            percent = neckPercent / 100.0f;
        }

        float maxStep = 0.45f;
        float sensitivity = Math.min(percent, 0.90f) * maxStep;

        float jitterX = (float) ((Math.random() - 0.5) * 2.0);
        float jitterY = (float) ((Math.random() - 0.5) * 2.0);

        float fromX = centerX;
        float fromY = centerY;
        float toX = centerX + dx * sensitivity + jitterX;
        float toY = centerY + dy * sensitivity + jitterY;

        int duration = (currentMode == MODE_LIGHT) ? 70 : 55;

        AimAccessibilityService.instance.drag(fromX, fromY, toX, toY, duration);
    }

    @Override
    public void onDestroy() {
        if (virtualDisplay != null) virtualDisplay.release();
        if (projection != null) projection.stop();
        if (imageReader != null) imageReader.close();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
  }
