/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Receives links to custom Twitter domains (vxtwitter, fxtwitter, fixupx, xcancel, ...), rewrites
 * their host to x.com and hands them to the activity that opens x.com links in the app.
 *
 * The patch declares this activity with the custom hosts and stores the target activity, found in the
 * original manifest, in the {@link #TARGET_ACTIVITY_META_DATA} meta-data entry.
 */
@SuppressWarnings("unused")
public final class CustomLinkRedirectActivity extends Activity {
    static final String TARGET_ACTIVITY_META_DATA = "piko.custom_links.target_activity";
    private static final String CANONICAL_HOST = "x.com";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            redirect();
        } catch (Exception e) {
            NewXLogger.printException(() -> "Failed to open custom link", e);
        }
        finish();
    }

    private void redirect() throws PackageManager.NameNotFoundException {
        Intent source = getIntent();
        Uri uri = source == null ? null : source.getData();
        if (uri == null) return;

        String targetActivity = readTargetActivity();
        if (targetActivity == null) {
            NewXLogger.printInfo(() -> "Custom link target activity is missing");
            return;
        }

        Intent forward = new Intent(source);
        forward.setData(rewrite(uri));
        forward.setClassName(this, targetActivity);
        forward.setPackage(getPackageName());
        startActivity(forward);
    }

    @Nullable
    private String readTargetActivity() throws PackageManager.NameNotFoundException {
        ActivityInfo info = getPackageManager().getActivityInfo(getComponentName(), PackageManager.GET_META_DATA);
        return info.metaData == null ? null : info.metaData.getString(TARGET_ACTIVITY_META_DATA);
    }

    static Uri rewrite(Uri uri) {
        return uri.buildUpon()
                .scheme("https")
                .encodedAuthority(CANONICAL_HOST)
                .build();
    }
}
