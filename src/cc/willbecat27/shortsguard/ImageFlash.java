// SPDX-License-Identifier: AGPL-3.0-or-later
package cc.willbecat27.shortsguard;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class ImageFlash {
    private final AccessibilityService service;
    private final Handler handler;
    private final SharedPreferences prefs;
    private final WindowManager windows;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Runnable hide = this::dismiss;
    private ImageView overlay;
    private Bitmap cached;
    private String cachedUri;
    private boolean loading;
    private boolean closed;

    ImageFlash(AccessibilityService service, Handler handler) {
        this.service = service;
        this.handler = handler;
        prefs = service.getSharedPreferences(MainActivity.PREFS, AccessibilityService.MODE_PRIVATE);
        windows = service.getSystemService(WindowManager.class);
    }

    void showIfEnabled() {
        if (closed || loading || !prefs.getBoolean(MainActivity.ENABLED, false)) return;
        String uri = prefs.getString(MainActivity.IMAGE, null);
        if (uri == null) return;
        if (uri.equals(cachedUri) && cached != null) {
            show(cached);
            return;
        }
        loading = true;
        loader.execute(() -> {
            Bitmap bitmap = decode(Uri.parse(uri));
            handler.post(() -> {
                loading = false;
                if (closed || bitmap == null || !uri.equals(prefs.getString(MainActivity.IMAGE, null))) return;
                cached = bitmap;
                cachedUri = uri;
                if (prefs.getBoolean(MainActivity.ENABLED, false)) show(bitmap);
            });
        });
    }

    private Bitmap decode(Uri uri) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = service.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, options);
        } catch (IOException | SecurityException error) { return null; }
        if (options.outWidth <= 0 || options.outHeight <= 0) return null;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1024) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        try (InputStream input = service.getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(input, null, options);
        } catch (IOException | SecurityException error) { return null; }
    }

    private void show(Bitmap bitmap) {
        dismiss();
        ImageView image = new ImageView(service);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(bitmap);
        android.util.DisplayMetrics metrics = service.getResources().getDisplayMetrics();
        int size = Math.round(Math.min(metrics.widthPixels, metrics.heightPixels) * 0.68f);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        try {
            windows.addView(image, params);
        } catch (WindowManager.BadTokenException | SecurityException error) {
            return;
        }
        overlay = image;
        android.util.Log.i("ShortsGuard", "Image flash shown");
        handler.postDelayed(hide, 1000);
    }

    void dismiss() {
        handler.removeCallbacks(hide);
        if (overlay != null) {
            windows.removeViewImmediate(overlay);
            overlay = null;
        }
    }

    void close() {
        closed = true;
        dismiss();
        loader.shutdownNow();
        cached = null;
    }
}
