package com.pusula.app

import android.content.Context
import androidx.webkit.WebViewAssetLoader

internal const val CAMP_MAP_URL = "https://appassets.androidplatform.net/assets/camp_map.html"

/** Asset interception streams files on WebView's worker thread, not the UI thread. */
internal fun campAssetLoader(context: Context, campsJson: ByteArray = "[]".toByteArray()): WebViewAssetLoader = WebViewAssetLoader.Builder()
    .addPathHandler("/feed/", WebViewAssetLoader.PathHandler { path ->
        if (path == "camps.json") android.webkit.WebResourceResponse("application/json", "UTF-8", java.io.ByteArrayInputStream(campsJson)) else null
    })
    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context.applicationContext))
    .build()
