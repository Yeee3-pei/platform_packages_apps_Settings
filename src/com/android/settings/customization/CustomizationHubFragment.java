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
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.SwitchPreference;

import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

/** Hub page for ROM customizations: tuner entry, heads-up timeout, lockscreen info. */
public class CustomizationHubFragment extends SettingsPreferenceFragment {

    private static final String KEY_HEADS_UP_TIMEOUT = "heads_up_timeout";
    private static final String KEY_HEADS_UP_TIMEOUT_ENABLED = "heads_up_timeout_enabled";
    private static final String KEY_LOCKSCREEN_BATTERY_INFO = "lockscreen_battery_info";
    private static final String KEY_ZRAM = "zram_size";
    private static final String PROP_ZRAM_ENABLED = "persist.froggerpro.zram.enabled";
    private static final String PROP_ZRAM_SIZE = "persist.froggerpro.zram.size";

    private void wireSystemSettingSwitch(String key, String settingKey, int def) {
        SwitchPreference sw = findPreference(key);
        if (sw == null) return;
        sw.setChecked(Settings.System.getIntForUser(getContentResolver(),
                settingKey, def, UserHandle.USER_CURRENT) == 1);
        sw.setOnPreferenceChangeListener((pref, newValue) -> {
            Settings.System.putIntForUser(getContentResolver(), settingKey,
                    (Boolean) newValue ? 1 : 0, UserHandle.USER_CURRENT);
            return true;
        });
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DASHBOARD_SUMMARY;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.customization_hub;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Widgets persist to SharedPreferences by default; bridge them to Settings.System.
        wireSystemSettingSwitch(KEY_HEADS_UP_TIMEOUT_ENABLED,
                Settings.System.HEADS_UP_TIMEOUT_ENABLED, 0);
        wireSystemSettingSwitch(KEY_LOCKSCREEN_BATTERY_INFO,
                Settings.System.LOCKSCREEN_BATTERY_INFO, 1);
        ListPreference timeout = findPreference(KEY_HEADS_UP_TIMEOUT);
        if (timeout != null) {
            timeout.setValue(String.valueOf(Settings.System.getIntForUser(
                    getContentResolver(), Settings.System.HEADS_UP_TIMEOUT,
                    5, UserHandle.USER_CURRENT)));
            timeout.setOnPreferenceChangeListener((pref, newValue) -> {
                Settings.System.putIntForUser(getContentResolver(),
                        Settings.System.HEADS_UP_TIMEOUT,
                        Integer.parseInt((String) newValue), UserHandle.USER_CURRENT);
                return true;
            });
        }
        // ZRAM size/enable: init reads persist.froggerpro.zram.* at boot
        // (see device/nothing/froggerPro/init/init.froggerpro.zram.rc).
        ListPreference zram = findPreference(KEY_ZRAM);
        if (zram != null) {
            boolean zramOn = SystemProperties.getBoolean(PROP_ZRAM_ENABLED, true);
            zram.setValue(zramOn ? SystemProperties.get(PROP_ZRAM_SIZE, "4G") : "off");
            zram.setOnPreferenceChangeListener((pref, newValue) -> {
                String v = (String) newValue;
                if ("off".equals(v)) {
                    SystemProperties.set(PROP_ZRAM_ENABLED, "0");
                } else {
                    SystemProperties.set(PROP_ZRAM_SIZE, v);
                    SystemProperties.set(PROP_ZRAM_ENABLED, "1");
                }
                return true;
            });
        }
    }
}
