package com.pusula.app

import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.webkit.WebView
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.*
import com.pusula.app.presentation.LocalWeatherState
import com.pusula.app.ui.weather.WeatherIndicatorContent
import com.pusula.app.ui.store.storeItems
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

class DiscoveryPolishInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private fun web(view: View): WebView? {
        if (view is WebView) return view
        if (view is ViewGroup) for (index in 0 until view.childCount) web(view.getChildAt(index))?.let { return it }
        return null
    }
    private fun find(node: AccessibilityNodeInfo?, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node == null) return null
        if (predicate(node)) return node
        for (index in 0 until node.childCount) find(node.getChild(index), predicate)?.let { return it }
        return null
    }
    private fun waitFor(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        repeat(100) { find(instrumentation.uiAutomation.rootInActiveWindow,predicate)?.let { return it };Thread.sleep(100) }
        error("Map control not found")
    }
    private fun tap(node: AccessibilityNodeInfo) {
        var target=node
        while(!target.isClickable && target.parent!=null)target=target.parent
        assertTrue(target.performAction(AccessibilityNodeInfo.ACTION_CLICK));Thread.sleep(400)
    }
    private fun save(name: String) {
        val folder=File(instrumentation.targetContext.getExternalFilesDir(null),"polish-107").apply{mkdirs()}
        requireNotNull(instrumentation.uiAutomation.takeScreenshot()).let{bitmap->File(folder,"$name.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()}
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Test fun discoveryStartsWithTheInteractiveMapAndKeepsSourcesBehindInfo() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("polishUiProbe")=="true")
        val automation=instrumentation.uiAutomation
        val activity=instrumentation.startActivitySync(Intent(instrumentation.targetContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        Thread.sleep(1200);instrumentation.waitForIdleSync()
        val camps=PreviewFixtures.camps
        try{
            for(dark in listOf(false,true)){
                instrumentation.runOnMainSync{activity.setContent{PusulaTheme(dark){
                    Scaffold(containerColor=MaterialTheme.colorScheme.background,
                        topBar={CenterAlignedTopAppBar(title={PusulaBrand()},actions={WeatherIndicatorContent(LocalWeatherState(weather=PreviewFixtures.weather),true,{})},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.surfaceContainer))},
                        bottomBar={PusulaNavigationBar(1){}}){padding->
                        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                            campExploreItems(CampFeed(CampSnapshot(camps,camps,1794556800000,true)),camps,"","Tümü",false,0,{},{},{},{false},{},{},{})
                        }
                    }
                }}}
                val ready=AtomicBoolean(false)
                for(i in 0 until 160){
                    instrumentation.runOnMainSync{web(activity.window.decorView)?.evaluateJavascript("window.__campMapReady===true"){ready.set(it=="true")}}
                    if(ready.get())break
                    Thread.sleep(200)
                }
                assertTrue("Map did not initialize",ready.get())
                instrumentation.runOnMainSync{
                    val view=requireNotNull(web(activity.window.decorView));val position=IntArray(2);view.getLocationOnScreen(position)
                    assertTrue("Map is below the initial screen",position[1]<220*activity.resources.displayMetrics.density)
                }
                Thread.sleep(1800);automation.waitForIdle(500,5000)
                assertNull(find(automation.rootInActiveWindow){it.text?.toString()?.startsWith("Kaynak: OpenStreetMap")==true})
                save(if(dark)"discovery-dark" else "discovery-light")
            }
            tap(waitFor{it.contentDescription?.toString()=="Harita bilgileri"})
            waitFor{it.text?.toString()?.contains("OpenStreetMap / Overpass")==true}
            tap(waitFor{it.text?.toString()=="Kapat"})
            tap(waitFor{it.contentDescription?.toString()=="Haritayı tam ekran aç"})
            Thread.sleep(2200)
            val mapNode=waitFor{it.className?.toString()=="android.webkit.WebView"}
            val screen=android.graphics.Rect();mapNode.getBoundsInScreen(screen)
            assertTrue("Full-screen map must fill the screen",screen.height()>activity.resources.displayMetrics.heightPixels*.75)
            save("map-fullscreen")
            tap(waitFor{it.contentDescription?.toString()=="Haritadan çık"})
        }finally{instrumentation.runOnMainSync{activity.finish()}}
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test fun storeUsesTheRefinedHeroAndRedSavedHeart() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("polishUiProbe")=="true")
        val automation=instrumentation.uiAutomation
        val activity=instrumentation.startActivitySync(Intent(instrumentation.targetContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        Thread.sleep(1200);instrumentation.waitForIdleSync()
        try{
            instrumentation.runOnMainSync{activity.setContent{PusulaTheme(false){
                Scaffold(containerColor=MaterialTheme.colorScheme.background,topBar={CenterAlignedTopAppBar(title={PusulaBrand()},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.surfaceContainer))},bottomBar={PusulaNavigationBar(0){}}){padding->
                    LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
                        storeItems(DemoCatalog.products,false,null,"","Tümü",{},{},{},setOf(DemoCatalog.products.first().id),{})
                    }
                }
            }}}
            Thread.sleep(1800);automation.waitForIdle(500,5000);save("store-light")
        }finally{instrumentation.runOnMainSync{activity.finish()}}
    }
}
