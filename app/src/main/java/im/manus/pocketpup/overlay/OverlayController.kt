package im.manus.pocketpup.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import dagger.hilt.android.qualifiers.ApplicationContext
import im.manus.pocketpup.core.designsystem.theme.PocketPupTheme
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OverlayController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var composeView: ComposeView? = null

    fun showOverlay(content: @Composable () -> Unit) {
        if (composeView != null) return

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
        }

        composeView = ComposeView(context).apply {
            setContent {
                PocketPupTheme {
                    content()
                }
            }
            
            // Required for Compose in WindowManager
            val lifecycleOwner = object : LifecycleOwner {
                private val lifecycleRegistry = LifecycleRegistry(this)
                init { lifecycleRegistry.currentState = Lifecycle.State.RESUMED }
                override val lifecycle: Lifecycle = lifecycleRegistry
            }
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(object : ViewModelStoreOwner {
                override val viewModelStore: ViewModelStore = ViewModelStore()
            })
            // setViewTreeSavedStateRegistryOwner is harder to mock/stub without a real activity context, 
            // but for simple Compose it might not be strictly needed unless using certain features.
        }

        windowManager.addView(composeView, params)
    }

    fun hideOverlay() {
        composeView?.let {
            windowManager.removeView(it)
            composeView = null
        }
    }
    
    fun updatePosition(x: Int, y: Int) {
        composeView?.let { view ->
            val params = view.layoutParams as WindowManager.LayoutParams
            params.x = x
            params.y = y
            windowManager.updateViewLayout(view, params)
        }
    }
}
