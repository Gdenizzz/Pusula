package com.pusula.app

import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.RenderProcessGoneDetail
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import org.json.JSONObject
import androidx.compose.ui.res.painterResource
import com.pusula.app.ui.camps.CampMapToolbar
import com.pusula.app.data.Campsite

private data class CampViewport(val lat: Double, val lon: Double, val zoom: Double)

@Composable fun TurkeyCampMap(camps: List<Campsite>, onSelectCamp: (String) -> Unit) {
 if (androidx.compose.ui.platform.LocalInspectionMode.current) { CampMapDesignPreview(camps); return }
 val mapJson by produceState<ByteArray?>(null, camps) {
  value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.pusula.app.data.mapCampsJson(camps) }
 }
 val selection by rememberUpdatedState(onSelectCamp)
 val campsById = remember(camps) { camps.associateBy { it.id } }
 var fullscreen by remember { mutableStateOf(false) }
 var failed by remember { mutableStateOf(false) }
 var attempt by remember { mutableIntStateOf(0) }
 var web by remember { mutableStateOf<WebView?>(null) }
 var viewport by remember { mutableStateOf<CampViewport?>(null) }
 fun switchSize(expanded: Boolean) {
  val current = web
  if (current == null || failed) { fullscreen = expanded; return }
  current.evaluateJavascript("window.getCampView ? window.getCampView() : null") { raw ->
   viewport = runCatching {
    val obj=JSONObject(raw)
    val lat=obj.getDouble("lat"); val lon=obj.getDouble("lon"); val zoom=obj.getDouble("zoom")
    require(lat in -90.0..90.0 && lon in -180.0..180.0 && zoom in 3.0..18.0)
    CampViewport(lat,lon,zoom)
   }.getOrNull()
   fullscreen = expanded
  }
 }
 @Composable fun MapContent(modifier: Modifier) {
  if (failed) Column(modifier.padding(20.dp)) {
   Text("Harita yüklenemedi.")
   Button(onClick = { failed=false; attempt++ }) { Text("Yeniden dene") }
  } else if (mapJson == null) { Box(modifier, contentAlignment=androidx.compose.ui.Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp), strokeWidth=3.dp) } } else key(fullscreen,attempt,mapJson) {
   AndroidView(modifier=modifier,factory={ctx ->
    val assetLoader = campAssetLoader(ctx, mapJson!!)
    object : WebView(ctx) {
     override fun dispatchTouchEvent(event: MotionEvent): Boolean {
      when (event.actionMasked) {
       MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_DOWN -> parent?.requestDisallowInterceptTouchEvent(true)
       MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> parent?.requestDisallowInterceptTouchEvent(false)
      }
      return super.dispatchTouchEvent(event)
     }
    }.apply {
     web=this
     layoutParams=ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
     settings.javaScriptEnabled=true
     settings.domStorageEnabled=true
     settings.allowFileAccess=false
     settings.allowContentAccess=false
     settings.userAgentString += " Pusula/0.1 (+https://github.com/Gdenizzz/Pusula)"
     webViewClient=object : WebViewClient() {
      override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest): android.webkit.WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)
      override fun shouldOverrideUrlLoading(view:WebView?,request:WebResourceRequest?):Boolean {
       val target=request?.url
       if (target?.scheme=="https" && target.host in setOf("www.openstreetmap.org","openstreetmap.org","www.geoboundaries.org")) {
        runCatching { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,target)) }
       }
       return true
      }
      override fun onPageFinished(view:WebView?,url:String?) {
       viewport?.let { v -> view?.evaluateJavascript("window.restoreCampView && window.restoreCampView(${v.lat},${v.lon},${v.zoom});",null) }
       view?.evaluateJavascript("window.refreshCampMap && window.refreshCampMap();",null)
      }
      override fun onRenderProcessGone(view:WebView,detail:RenderProcessGoneDetail):Boolean {
       (view.parent as? ViewGroup)?.removeView(view)
       view.tag="renderer-gone"; view.destroy(); web=null; failed=true
       return true
      }
     }
     val mapView=this
     addJavascriptInterface(object {
      @android.webkit.JavascriptInterface fun ready(campCount: Int, provinceCount: Int) {
       mapView.post {
        viewport?.let { v -> mapView.evaluateJavascript("window.restoreCampView && window.restoreCampView(${v.lat},${v.lon},${v.zoom});",null) }
        mapView.evaluateJavascript("window.refreshCampMap && window.refreshCampMap();",null)
        android.util.Log.i("PusulaMap", "Map ready: $campCount camps, $provinceCount provinces")
       }
      }
      @android.webkit.JavascriptInterface fun directions(id:String) {
       if (id in campsById) mapView.post {
        val camp=campsById[id]
        if (camp!=null) {
         val intent=android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(com.pusula.app.data.campDirectionsUrl(camp)))
         try { ctx.startActivity(intent) } catch (_: android.content.ActivityNotFoundException) { android.widget.Toast.makeText(ctx,"Yol tarifi için bir harita veya tarayıcı uygulaması gerekiyor.",android.widget.Toast.LENGTH_LONG).show() }
        }
       }
      }
      @android.webkit.JavascriptInterface fun selectCamp(id:String) {
       if (id in campsById) mapView.post { fullscreen=false; selection(id) }
      }
     },"PusulaCamp")
     loadUrl(CAMP_MAP_URL)
    }
   },onRelease={view ->
    if (web===view) web=null
    if (view.tag!="renderer-gone") { view.removeJavascriptInterface("PusulaCamp"); view.stopLoading(); view.removeAllViews(); view.destroy() }
   })
  }
 }
 Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .65f))) {
  Column {
   CampMapToolbar(onReset = { viewport=null; web?.evaluateJavascript("window.resetCampView && window.resetCampView();",null) }, onExpand = { switchSize(true) })
   if (!fullscreen) MapContent(Modifier.fillMaxWidth().height(360.dp))
  }
 }
 if (fullscreen) Dialog(onDismissRequest={switchSize(false)},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
  val dialogView=LocalView.current
  val lightBars=MaterialTheme.colorScheme.surface.luminance() > .5f
  SideEffect {
   val dialogWindow=(dialogView.parent as? DialogWindowProvider)?.window
   if(dialogWindow!=null) WindowCompat.getInsetsController(dialogWindow,dialogView).apply {
    isAppearanceLightStatusBars=lightBars
    isAppearanceLightNavigationBars=lightBars
   }
  }
  Surface(Modifier.fillMaxSize()) { Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
   Row(Modifier.fillMaxWidth().padding(horizontal=8.dp), verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
    Text("Kamp haritası", style=MaterialTheme.typography.titleMedium, modifier=Modifier.weight(1f).padding(start=12.dp))
    IconButton(onClick={viewport=null;web?.evaluateJavascript("window.resetCampView && window.resetCampView();",null)}) { Icon(painterResource(R.drawable.ic_map_reset), contentDescription="Türkiye'ye dön") }
    IconButton(onClick={switchSize(false)}) { Icon(painterResource(R.drawable.ic_action_close), contentDescription="Haritadan çık") }
   }
   MapContent(Modifier.fillMaxWidth().weight(1f))
  } }
 }
}
