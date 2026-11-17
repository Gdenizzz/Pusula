package com.pusula.app

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.presentation.CustomerViewModel
import com.pusula.app.presentation.SessionViewModel
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Lifecycle verification only: no screen capture, touch automation or account mutation. */
class ArchitectureLifecycleInstrumentedTest {
    @Test fun activityRecreationRetainsSessionAndCustomerState() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val original = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as MainActivity
        val application = original.application
        var recreated: MainActivity? = null
        val resumed = CountDownLatch(1)
        val callback = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (activity is MainActivity && activity !== original) {
                    recreated = activity; resumed.countDown()
                }
            }
            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        }
        lateinit var customer: CustomerViewModel
        lateinit var session: SessionViewModel
        var initialDark = false
        var initialized = false
        try {
            instrumentation.runOnMainSync {
                application.registerActivityLifecycleCallbacks(callback)
                customer = ViewModelProvider(original)[CustomerViewModel::class.java]
                session = ViewModelProvider(original)[SessionViewModel::class.java]
                initialDark = customer.state.value.dark
                initialized = true
                customer.setDarkTheme(!initialDark)
                original.recreate()
            }
            assertTrue("Recreated Activity did not resume", resumed.await(15, TimeUnit.SECONDS))
            instrumentation.waitForIdleSync()
            instrumentation.runOnMainSync {
                val next = requireNotNull(recreated)
                assertSame(customer, ViewModelProvider(next)[CustomerViewModel::class.java])
                assertSame(session, ViewModelProvider(next)[SessionViewModel::class.java])
                assertEquals(!initialDark, customer.state.value.dark)
                assertNull(session.auth.account)
                assertFalse(session.catalog.roleConfirmed)
                assertTrue(session.orders.list.isEmpty())
            }
        } finally {
            instrumentation.runOnMainSync {
                application.unregisterActivityLifecycleCallbacks(callback)
                if (initialized) customer.setDarkTheme(initialDark)
                (recreated ?: original).finish()
            }
        }
    }
}
