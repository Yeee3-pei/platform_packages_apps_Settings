/*
 * Copyright (C) 2026 CalyxOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.customization;

import android.app.settings.SettingsEnums;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.ListPreference;

import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

/** QS tile layout (columns/rows); keys are consumed by SystemUI QS panels. */
public class QSTileLayoutFragment extends SettingsPreferenceFragment {

    /** {pref key (= Settings.System name), Settings.System key, default}. */
    private static final String[][] SETTINGS = {
        {"qs_tiles_columns", Settings.System.QS_TILES_COLUMNS, "4"},
        {"qs_tiles_columns_landscape", Settings.System.QS_TILES_COLUMNS_LANDSCAPE, "4"},
        {"qs_tiles_rows", Settings.System.QS_TILES_ROWS, "4"},
        {"qs_tiles_rows_landscape", Settings.System.QS_TILES_ROWS_LANDSCAPE, "2"},
        {"qqs_tiles_rows", Settings.System.QQS_TILES_ROWS, "2"},
    };

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DASHBOARD_SUMMARY;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.qs_tile_layout;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Widgets persist to SharedPreferences by default; bridge them to Settings.System.
        for (String[] s : SETTINGS) {
            ListPreference pref = findPreference(s[0]);
            if (pref == null) continue;
            pref.setValue(String.valueOf(Settings.System.getIntForUser(
                    getContentResolver(), s[1],
                    Integer.parseInt(s[2]), UserHandle.USER_CURRENT)));
            pref.setOnPreferenceChangeListener((p, newValue) -> {
                Settings.System.putIntForUser(getContentResolver(), s[1],
                        Integer.parseInt((String) newValue), UserHandle.USER_CURRENT);
                return true;
            });
        }
    }
}
