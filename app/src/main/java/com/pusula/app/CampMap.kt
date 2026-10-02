package com.pusula.app

import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.pusula.app.data.Campsite
import java.net.URLEncoder

fun campMapUrl(camp: Campsite): String = "https://www.openstreetmap.org/search?query=" + URLEncoder.encode(camp.mapQuery, "UTF-8")
fun googleMapUrl(camp: Campsite): String = "https://www.google.com/maps/search/?api=1&query=" + URLEncoder.encode(camp.mapQuery, "UTF-8")

@Composable fun CampMap(camp: Campsite) {
    val uri = LocalUriHandler.current
    var opened by remember(camp.name) { mutableStateOf(false) }
    var loading by remember(camp.name) { mutableStateOf(false) }
    var failed by remember(camp.name) { mutableStateOf(false) }
    var attempt by remember(camp.name) { mutableIntStateOf(0) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Konum ve harita", style = MaterialTheme.typography.titleLarge)
            Text("${camp.name} · ${camp.city}")
            if (!opened) Button(onClick = { opened = true }, modifier = Modifier.fillMaxWidth()) { Text("Haritayı göster") }
            if (opened) {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                key(camp.name, attempt) {
                    AndroidView(modifier = Modifier.fillMaxWidth().height(360.dp), factory = { context ->
                        WebView(context).apply {
                            setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            webViewClient = object : WebViewClient() {
                                override fun onRenderProcessGone(view: WebView, detail: android.webkit.RenderProcessGoneDetail): Boolean {
                                    (view.parent as? android.view.ViewGroup)?.removeView(view)
                                    view.destroy()
                                    opened = false; failed = true; loading = false
                                    return true
                                }
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) { loading = true; failed = false }
                                override fun onPageFinished(view: WebView?, url: String?) { loading = false }
                                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) { if (request?.isForMainFrame == true) { loading = false; failed = true } }
                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val host = request?.url?.host.orEmpty()
                                    return !(request?.url?.scheme == "https" && (host == "www.openstreetmap.org" || host == "openstreetmap.org"))
                                }
                            }
                            loadUrl(campMapUrl(camp))
                        }
                    }, onRelease = { it.stopLoading(); it.destroy() })
                }
                Text("© OpenStreetMap contributors", style = MaterialTheme.typography.labelSmall)
                Text("Harita, yer adıyla arama sonucunu gösterir. Sonucun doğru tesise ait olduğunu kontrol et.", style = MaterialTheme.typography.bodySmall)
                if (failed) OutlinedButton(onClick = { attempt++ }) { Text("Haritayı yeniden yükle") }
            }
            OutlinedButton(onClick = { uri.openUri(googleMapUrl(camp)) }, modifier = Modifier.fillMaxWidth()) { Text("Google Haritalar'da aç ↗") }
        }
    }
}
