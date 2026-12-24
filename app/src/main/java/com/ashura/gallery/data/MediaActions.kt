package com.ashura.gallery.data

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.net.Uri
import android.provider.MediaStore
import androidx.annotation.RequiresApi

fun Context.shareImage(uri: Uri) {
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"; putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(i, "Share"))
}

@RequiresApi(30)
fun Context.deleteRequestIntentSender(uris: List<Uri>): IntentSender =
    MediaStore.createDeleteRequest(contentResolver, uris).intentSender

fun Context.deleteDirect(uris: List<Uri>): Boolean =
    uris.all { runCatching { contentResolver.delete(it, null, null) }.getOrDefault(0) > 0 }
