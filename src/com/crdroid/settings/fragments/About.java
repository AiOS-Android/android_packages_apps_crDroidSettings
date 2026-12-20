package com.crdroid.settings.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import androidx.preference.Preference;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

@SearchIndexable
public class About extends SettingsPreferenceFragment {

    public static final String TAG = "About";
    private static final String KEY_CRDROID_SOURCE = "crdroid_source";
    private Preference mSourceUrl;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.crdroid_settings_about);
        mSourceUrl = findPreference(KEY_CRDROID_SOURCE);
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference == mSourceUrl && getContext() != null) {
            new AlertDialog.Builder(getContext())
                    .setTitle(R.string.crdroid_source_title)
                    .setMessage("未搭建仓库……")
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return true;
        }
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CRDROID_SETTINGS;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.crdroid_settings_about);
}
