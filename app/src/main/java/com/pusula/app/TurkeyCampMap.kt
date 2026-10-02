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
import org.json.JSONObject

private data class CampViewport(val lat: Double, val lon: Double, val zoom: Double)

@Composable fun TurkeyCampMap(onSelectCamp: (String) -> Unit) {
 val selection by rememberUpdatedState(onSelectCamp)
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
   Text("Harita motoru kapandı.")
   Button(onClick = { failed=false; attempt++ }) { Text("Yeniden dene") }
  } else key(fullscreen,attempt) {
   AndroidView(modifier=modifier,factory={ctx ->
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
     settings.javaScriptEnabled=true
     settings.domStorageEnabled=true
     settings.allowFileAccess=false
     settings.allowContentAccess=false
     settings.userAgentString += " Pusula/0.1 (+https://github.com/Gdenizzz/Pusula)"
     webViewClient=object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view:WebView?,request:WebResourceRequest?):Boolean=true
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
     fun asset(name:String)=ctx.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
     val validIds=org.json.JSONArray(asset("selected_camps.json")).let { rows -> (0 until rows.length()).map { rows.getJSONObject(it).getString("id") }.toSet() }
     val mapView=this
     addJavascriptInterface(object {
      @android.webkit.JavascriptInterface fun directions(id:String) {
       if (id in validIds) mapView.post {
        val camp=com.pusula.app.data.readMapCamps(ctx).firstOrNull { it.id==id }
        if (camp!=null) {
         val intent=android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(com.pusula.app.data.campDirectionsUrl(camp)))
         try { ctx.startActivity(intent) } catch (_: android.content.ActivityNotFoundException) { android.widget.Toast.makeText(ctx,"Yol tarifi için bir harita veya tarayıcı uygulaması gerekiyor.",android.widget.Toast.LENGTH_LONG).show() }
        }
       }
      }
      @android.webkit.JavascriptInterface fun selectCamp(id:String) {
       if (id in validIds) mapView.post { fullscreen=false; selection(id) }
      }
     },"PusulaCamp")
     val html=asset("camp_map.html").replace("__CAMPS__",asset("selected_camps.json").replace("<","\\u003c")).replace("__PROVINCES__",asset("turkey_provinces.geojson").replace("<","\\u003c"))
     loadDataWithBaseURL("https://pusula.local/",html,"text/html","UTF-8",null)
    }
   },onRelease={view ->
    if (web===view) web=null
    if (view.tag!="renderer-gone") { view.removeJavascriptInterface("PusulaCamp"); view.stopLoading(); view.removeAllViews(); view.destroy() }
   })
  }
 }
 Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("Türkiye kamp haritası",style=MaterialTheme.typography.titleLarge)
  Text("Haritayı tek parmakla kaydır, iki parmakla yakınlaştır. + / − düğmelerini de kullanabilirsin.")
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   Button(onClick={switchSize(true)},modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text("Tam ekran") }
   OutlinedButton(onClick={viewport=null; web?.evaluateJavascript("window.resetCampView && window.resetCampView();",null)},modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text("Türkiye'ye dön") }
  }
  if (!fullscreen) MapContent(Modifier.fillMaxWidth().height(440.dp))
  Text("Her ilde bilgisi en dolu en fazla 5 isimli alan. İl sınırları: geoBoundaries / OpenStreetMap (2021), CC BY-SA 2.0.",style=MaterialTheme.typography.bodySmall)
  Text("© OpenStreetMap contributors · ODbL. Kamp kayıtları: 2 Ekim 2026. Harita zemini internet gerektirir.",style=MaterialTheme.typography.bodySmall)
 } }
 if (fullscreen) Dialog(onDismissRequest={switchSize(false)},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
  Surface(Modifier.fillMaxSize()) { Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
   Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    Button(onClick={switchSize(false)},modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text("Haritadan çık") }
    OutlinedButton(onClick={viewport=null;web?.evaluateJavascript("window.resetCampView && window.resetCampView();",null)},modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text("Türkiye'ye dön") }
   }
   MapContent(Modifier.fillMaxWidth().weight(1f))
  } }
 }
}
