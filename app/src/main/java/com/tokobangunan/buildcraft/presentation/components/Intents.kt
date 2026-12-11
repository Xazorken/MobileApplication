package com.tokobangunan.buildcraft.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent

/** Helper intent sistem (peta, telepon, browser, bagikan). Aman bila tidak ada aplikasi tujuan. */
object Intents {
    private fun Context.launch(intent: Intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka ini", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMapsSearch(context: Context, query: String) =
        context.launch(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query))))

    fun dial(context: Context, phone: String) =
        context.launch(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))

    fun openUrl(context: Context, url: String) =
        context.launch(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    /**
     * Link beli/situs toko di Chrome Custom Tabs (tetap di dalam alur aplikasi). Tanpa browser yang
     * mendukung Custom Tabs, jatuh ke browser biasa.
     */
    fun openInCustomTab(context: Context, url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                .build()
                .apply { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                .launchUrl(context, uri)
        } catch (_: ActivityNotFoundException) {
            openUrl(context, url)
        }
    }

    /**
     * Rute ke toko di Google Maps (Maps URLs resmi: /maps/dir/?api=1). [placeId] dari Places membuat
     * tujuan tepat ke tempat itu, bukan hanya koordinat.
     */
    fun openRoute(context: Context, latitude: Double, longitude: Double, placeId: String?) {
        val url = "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude" +
            (placeId?.let { "&destination_place_id=" + Uri.encode(it) } ?: "")
        openUrl(context, url)
    }

    /** Pengaturan aplikasi (mis. untuk mengizinkan lokasi setelah ditolak permanen). */
    fun openAppSettings(context: Context) =
        context.launch(
            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", context.packageName, null))
        )

    fun shareText(context: Context, text: String) =
        context.launch(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
                "Bagikan"
            )
        )
}
