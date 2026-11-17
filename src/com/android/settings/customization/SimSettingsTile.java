/*
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.customization;

import android.app.PendingIntent;
import android.content.Intent;
import android.service.quicksettings.TileService;

/** QS tile that opens the network/mobile-network page (data-SIM switching lives there). */
public class SimSettingsTile extends TileService {
    @Override
    public void onClick() {
        // U+: startActivityAndCollapse only accepts PendingIntent, raw Intent throws.
        // NETWORK_SETTINGS = "Network & internet" dashboard (has the SIM card row);
        // NETWORK_PROVIDER_SETTINGS would land on the Wi-Fi/Internet list instead.
        PendingIntent pi = PendingIntent.getActivity(
                this, 0,
                new Intent("android.settings.NETWORK_SETTINGS")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE);
        startActivityAndCollapse(pi);
    }
}
