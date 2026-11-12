package com.pusula.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pusula.app.data.photoUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import javax.net.ssl.HttpsURLConnection

private object PhotoCache : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
}
private fun downloadPhoto(url: String): Bitmap {
    PhotoCache.get(url)?.let { return it }
    val connection = URL(url).openConnection() as HttpsURLConnection
    try {
        connection.connectTimeout = 10_000; connection.readTimeout = 10_000
        connection.instanceFollowRedirects = false
        require(connection.responseCode == 200 && connection.contentType?.startsWith("image/") == true)
        val bytes = connection.inputStream.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= 5 * 1024 * 1024)
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        require(bytes.size <= 5 * 1024 * 1024)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample }) ?: error("Fotoğraf okunamadı")
        PhotoCache.put(url, bitmap)
        return bitmap
    } finally { connection.disconnect() }
}

@Composable fun ProductPhoto(url: String?, symbol: String, name: String, modifier: Modifier = Modifier, detailed: Boolean = false, productId: String? = null) {
    val illustration = productIllustration(productId)
    val inspecting = androidx.compose.ui.platform.LocalInspectionMode.current
    val valid = if (inspecting) null else url?.let(::photoUrl)
    var bitmap by remember(valid) { mutableStateOf<Bitmap?>(null) }
    var loading by remember(valid) { mutableStateOf(false) }
    var failed by remember(valid) { mutableStateOf(false) }
    var retry by remember(valid) { mutableIntStateOf(0) }
    LaunchedEffect(valid, retry) {
        if (valid == null) return@LaunchedEffect
        loading = true; failed = false
        try { bitmap = withContext(Dispatchers.IO) { downloadPhoto(valid) } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { failed = true }
        finally { loading = false }
    }
    val tint = MaterialTheme.colorScheme.secondaryContainer
    val accent = MaterialTheme.colorScheme.primary
    Box(modifier.clip(RoundedCornerShape(18.dp)).background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(tint, MaterialTheme.colorScheme.primaryContainer))), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
            drawCircle(accent.copy(alpha = .05f), size.height * .75f, androidx.compose.ui.geometry.Offset(size.width * .9f, size.height * .15f))
            drawCircle(accent.copy(alpha = .07f), size.height * .55f, androidx.compose.ui.geometry.Offset(size.width * .08f, size.height * .95f))
        }
        bitmap?.let { Image(it.asImageBitmap(), contentDescription = name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
        if (bitmap == null) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (loading) CircularProgressIndicator(Modifier.size(28.dp))
            else {
                if (illustration != null) {
                    Image(painter = androidx.compose.ui.res.painterResource(illustration), contentDescription = name,
                        modifier = Modifier.fillMaxWidth().height(if (detailed && !failed) 185.dp else 100.dp), contentScale = ContentScale.Fit)
                } else Text(symbol, fontSize = if (detailed) 64.sp else 38.sp)
                if (failed && detailed) {
                    Text("Fotoğraf yüklenemedi", style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { retry++ }) { Text("Tekrar dene") }
                }
            }
        }
    }
}
