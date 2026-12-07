// SPDX-License-Identifier: AGPL-3.0-or-later
package cc.willbecat27.shortsguard;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.Locale;

public final class ShortsService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable inspect = this::inspectForeground;
    private long lastExit;
    private String pendingPackage;
    private boolean inspectionScheduled;
    private ImageFlash imageFlash;

    @Override protected void onServiceConnected() {
        if (imageFlash != null) imageFlash.close();
        imageFlash = new ImageFlash(this, handler);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() == null) return;
        pendingPackage = event.getPackageName().toString();
        if (!isCandidate(pendingPackage)) {
            handler.removeCallbacks(inspect);
            inspectionScheduled = false;
        } else if (!inspectionScheduled) {
            inspectionScheduled = true;
            handler.postDelayed(inspect, 180);
        }
    }

    private static boolean isCandidate(String pkg) {
        return pkg.equals("com.google.android.youtube") || pkg.contains("chrome")
            || pkg.startsWith("org.mozilla.") || pkg.startsWith("org.chromium.")
            || pkg.startsWith("com.brave.") || pkg.startsWith("com.microsoft.emmx")
            || pkg.startsWith("com.sec.android.app.sbrowser") || pkg.startsWith("com.opera.")
            || pkg.startsWith("com.vivaldi.");
    }

    private void inspectForeground() {
        inspectionScheduled = false;
        if (SystemClock.uptimeMillis() - lastExit < 1250) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        if (root.getPackageName() == null || !root.getPackageName().toString().equals(pendingPackage)) {
            root.recycle();
            return;
        }
        if (!detect(root, pendingPackage)) return;
        lastExit = SystemClock.uptimeMillis();
        boolean exited = performGlobalAction(GLOBAL_ACTION_BACK)
            || performGlobalAction(GLOBAL_ACTION_HOME);
        if (imageFlash != null) imageFlash.showIfEnabled();
        android.util.Log.i("ShortsGuard", "Shorts detected; exit requested=" + exited
            + "; surface=" + (pendingPackage.equals("com.google.android.youtube") ? "app" : "web"));
    }

    private static boolean detect(AccessibilityNodeInfo root, String pkg) {
        boolean youtube = pkg.equals("com.google.android.youtube");
        boolean youtubeWeb = false;
        boolean shortsPlayer = false;
        boolean previousShort = false;
        boolean nextShort = false;
        ArrayDeque<AccessibilityNodeInfo> queue = new ArrayDeque<>();
        queue.add(root);
        try {
            for (int count = 0; !queue.isEmpty() && count < 700; count++) {
                AccessibilityNodeInfo node = queue.remove();
                try {
                    if (!node.isVisibleToUser()) continue;
                    String id = text(node.getViewIdResourceName());
                    String name = text(node.getText());
                    String label = text(node.getContentDescription());
                    if (youtube && (id.endsWith(":id/reel_watch_fragment")
                            || id.endsWith(":id/reel_player_page_container")
                            || id.endsWith(":id/reel_time_bar")
                            || id.endsWith(":id/reel_recycler"))) return true;
                    if (youtube && node.isSelected() && (isShorts(name) || isShorts(label))) return true;
                    if (!youtube && isAddressBar(id) && !node.isFocused() && isShortsUrl(name)) return true;
                    youtubeWeb |= name.equals("youtube") || label.equals("youtube") || label.equals("youtube home");
                    shortsPlayer |= name.equals("shorts player") || label.equals("shorts player")
                        || name.equals("쇼츠 플레이어") || label.equals("쇼츠 플레이어");
                    previousShort |= label.equals("previous short") || label.equals("이전 쇼츠");
                    nextShort |= label.equals("next short") || label.equals("다음 쇼츠");
                    for (int i = 0; i < node.getChildCount() && queue.size() < 700; i++) {
                        AccessibilityNodeInfo child = node.getChild(i);
                        if (child != null) queue.add(child);
                    }
                } finally { node.recycle(); }
            }
            return youtubeWeb && (shortsPlayer || (previousShort && nextShort));
        } finally {
            while (!queue.isEmpty()) queue.remove().recycle();
        }
    }

    private static boolean isShorts(String value) {
        return value.equals("shorts") || value.equals("쇼츠");
    }

    private static boolean isAddressBar(String id) {
        return id.endsWith(":id/url_bar") || id.endsWith(":id/mozac_browser_toolbar_url_view")
            || id.endsWith(":id/toolbar_url_text") || id.endsWith(":id/location_bar_edit_text");
    }

    static boolean isShortsUrl(String value) {
        try {
            URI uri = URI.create(value.contains("://") ? value : "https://" + value);
            String host = uri.getHost();
            String path = uri.getPath();
            return host != null && (host.equals("youtube.com") || host.endsWith(".youtube.com"))
                && path != null && (path.equals("/shorts") || path.startsWith("/shorts/"));
        } catch (IllegalArgumentException ignored) { return false; }
    }

    private static String text(CharSequence value) {
        return value == null ? "" : value.toString().trim().toLowerCase(Locale.ROOT);
    }

    @Override public void onInterrupt() {
        handler.removeCallbacks(inspect);
        inspectionScheduled = false;
    }
    @Override public void onDestroy() {
        handler.removeCallbacks(inspect);
        if (imageFlash != null) imageFlash.close();
        super.onDestroy();
    }
}
