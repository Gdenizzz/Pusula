package com.pusula.app

import android.content.Context
import androidx.webkit.WebViewAssetLoader

internal const val CAMP_MAP_URL = "https://appassets.androidplatform.net/assets/camp_map.html"

/** Asset interception streams files on WebView's worker thread, not the UI thread. */
internal fun campAssetLoader(context: Context): WebViewAssetLoader = WebViewAssetLoader.Builder()
    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context.applicationContext))
    .build()
