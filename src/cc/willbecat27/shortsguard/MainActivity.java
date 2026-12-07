// SPDX-License-Identifier: AGPL-3.0-or-later
package cc.willbecat27.shortsguard;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class MainActivity extends Activity {
    static final String PREFS = "shorts_flash";
    static final String ENABLED = "enabled";
    static final String IMAGE = "image";
    private static final int PICK_IMAGE = 10;
    private TextView imageStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 72, 48, 48);
        TextView title = new TextView(this);
        title.setText("Shorts Guard");
        title.setTextSize(32);
        layout.addView(title);
        TextView summary = new TextView(this);
        summary.setText("YouTube 앱, 브라우저, PWA에서 쇼츠 화면을 감지하면 뒤로 이동합니다. 인스타그램 릴스에는 동작하지 않습니다. 화면 데이터는 저장하거나 전송하지 않습니다.");
        summary.setTextSize(17);
        summary.setPadding(0, 32, 0, 32);
        layout.addView(summary);
        Button settings = new Button(this);
        settings.setText("접근성 설정 열기");
        settings.setOnClickListener(view -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(settings);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Switch flash = new Switch(this);
        flash.setText("쇼츠 감지 시 이미지 1초 표시");
        flash.setChecked(prefs.getBoolean(ENABLED, false));
        flash.setOnCheckedChangeListener((button, enabled) ->
            prefs.edit().putBoolean(ENABLED, enabled).apply());
        layout.addView(flash);
        Button pick = new Button(this);
        pick.setText("갤러리에서 이미지 선택");
        pick.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        });
        layout.addView(pick);
        imageStatus = new TextView(this);
        layout.addView(imageStatus);
        updateImageStatus();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout tabs = new LinearLayout(this);
        Button settingsTab = new Button(this);
        settingsTab.setText("설정");
        Button aboutTab = new Button(this);
        aboutTab.setText("정보");
        tabs.addView(settingsTab, new LinearLayout.LayoutParams(0, -2, 1));
        tabs.addView(aboutTab, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(tabs);
        ScrollView settingsPage = new ScrollView(this);
        settingsPage.addView(layout);
        ScrollView aboutPage = makeAboutPage();
        root.addView(settingsPage);
        root.addView(aboutPage);
        Runnable showSettings = () -> {
            settingsPage.setVisibility(View.VISIBLE);
            aboutPage.setVisibility(View.GONE);
            settingsTab.setEnabled(false);
            aboutTab.setEnabled(true);
        };
        settingsTab.setOnClickListener(view -> showSettings.run());
        aboutTab.setOnClickListener(view -> {
            settingsPage.setVisibility(View.GONE);
            aboutPage.setVisibility(View.VISIBLE);
            settingsTab.setEnabled(true);
            aboutTab.setEnabled(false);
        });
        showSettings.run();
        setContentView(root);
        root.requestApplyInsets();
    }

    private ScrollView makeAboutPage() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(48, 48, 48, 48);
        String version;
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException error) {
            version = "확인 불가";
        }
        TextView details = new TextView(this);
        details.setTextSize(17);
        details.setText("Shorts Guard " + version
            + "\n" + getPackageName()
            + "\n\n앱 라이선스: GNU AGPL 3.0 이상 (AGPL-3.0-or-later)"
            + "\n포함된 외부 라이브러리: 없음"
            + "\nAndroid 기본 API를 사용합니다. Android SDK Build Tools와 JDK는 빌드에만 사용합니다."
            + "\n런처 아이콘: 프로젝트용 생성 이미지");
        body.addView(details);
        Button license = new Button(this);
        license.setText("오픈소스 라이선스 전문");
        license.setOnClickListener(view -> showLicense());
        body.addView(license);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        return scroll;
    }

    private void showLicense() {
        String license;
        try (InputStream input = getAssets().open("LICENSE");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int count; (count = input.read(buffer)) != -1;) output.write(buffer, 0, count);
            license = output.toString("UTF-8");
        } catch (IOException error) {
            Toast.makeText(this, "라이선스 파일을 읽지 못했어요.", Toast.LENGTH_LONG).show();
            return;
        }
        TextView text = new TextView(this);
        text.setText(license);
        text.setTextIsSelectable(true);
        text.setPadding(48, 24, 48, 24);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(text);
        new AlertDialog.Builder(this).setTitle("GNU Affero General Public License")
            .setView(scroll).setPositiveButton("닫기", null).show();
    }

    private void updateImageStatus() {
        imageStatus.setText(getSharedPreferences(PREFS, MODE_PRIVATE).contains(IMAGE)
            ? "이미지 선택됨" : "선택한 이미지 없음");
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_IMAGE || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException error) {
            Toast.makeText(this, "이 이미지의 읽기 권한을 유지할 수 없어요.", Toast.LENGTH_LONG).show();
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String previous = prefs.getString(IMAGE, null);
        prefs.edit().putString(IMAGE, uri.toString()).apply();
        if (previous != null && !previous.equals(uri.toString())) {
            try {
                getContentResolver().releasePersistableUriPermission(
                    Uri.parse(previous), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) { }
        }
        updateImageStatus();
    }
}
