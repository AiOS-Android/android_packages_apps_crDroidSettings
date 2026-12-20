package com.crdroid.settings.fragments.notifications;

import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AiosMiPushSpoof extends SettingsPreferenceFragment {

    private static final String KEY_MIPUSH_PACKAGES = "aios_mipush_packages";
    private final Set<String> mEnabledPackages = new HashSet<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() != null) {
            getActivity().setTitle(R.string.aios_mipush_spoof_title);
        }
        Context context = getContext();
        if (context == null) return;

        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(screen);

        Preference info = new Preference(context);
        info.setSelectable(false);
        info.setSummary(R.string.aios_mipush_spoof_footer);
        screen.addPreference(info);

        loadEnabledPackages(context.getContentResolver());

        PackageManager pm = context.getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        List<ApplicationInfo> userApps = new ArrayList<>();
        for (ApplicationInfo ai : apps) {
            if ((ai.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                userApps.add(ai);
            }
        }
        Collections.sort(userApps, Comparator.comparing(a -> pm.getApplicationLabel(a).toString(),
                String.CASE_INSENSITIVE_ORDER));

        for (ApplicationInfo ai : userApps) {
            final String pkg = ai.packageName;
            SwitchPreference pref = new SwitchPreference(context);
            pref.setKey("mipush_" + pkg);
            pref.setTitle(pm.getApplicationLabel(ai));
            pref.setSummary(pkg);
            pref.setIcon(pm.getApplicationIcon(ai));
            pref.setChecked(mEnabledPackages.contains(pkg));
            pref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = (Boolean) newValue;
                if (enabled) {
                    mEnabledPackages.add(pkg);
                } else {
                    mEnabledPackages.remove(pkg);
                }
                saveEnabledPackages(context.getContentResolver());
                return true;
            });
            screen.addPreference(pref);
        }
    }

    private void loadEnabledPackages(ContentResolver cr) {
        mEnabledPackages.clear();
        String raw = Settings.Global.getString(cr, KEY_MIPUSH_PACKAGES);
        if (raw != null && !raw.isEmpty()) {
            for (String p : raw.split(",")) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) {
                    mEnabledPackages.add(trimmed);
                }
            }
        }
    }

    private void saveEnabledPackages(ContentResolver cr) {
        StringBuilder sb = new StringBuilder();
        for (String p : mEnabledPackages) {
            if (sb.length() > 0) sb.append(",");
            sb.append(p);
        }
        Settings.Global.putString(cr, KEY_MIPUSH_PACKAGES, sb.toString());
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CRDROID_SETTINGS;
    }
}
