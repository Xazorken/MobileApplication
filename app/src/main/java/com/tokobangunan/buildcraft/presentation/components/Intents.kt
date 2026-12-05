package com.tokobangunan.buildcraft.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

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

    fun shareText(context: Context, text: String) =
        context.launch(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
                "Bagikan"
            )
        )
}
