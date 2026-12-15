package com.gamebooster.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.ViewModelProvider
import com.gamebooster.presentation.overlay.OverlayView
import com.gamebooster.presentation.overlay.OverlayViewModel
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class FloatingOverlayService : Service(), LifecycleOwner, ViewModelStoreOwner {

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null
    private var panelView: View? = null
    private var isPanelOpen = false
    private var bubblePositionX = 0
    private var bubblePositionY = 0
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var initialX = 0
    private var initialY = 0

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val appViewModelStore = ViewModelStore()
    override val lifecycle: androidx.lifecycle.Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = appViewModelStore
    private lateinit var overlayViewModel: OverlayViewModel

    override fun onCreate() {
        super.onCreate()
        lifecycleRegistry.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_RESUME)

        overlayViewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application)).get(OverlayViewModel::class.java)
        createBubble()
        createPanel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "TOGGLE") {
            togglePanel()
        } else if (intent?.action == "SHOW") {
            showBubble()
        } else if (intent?.action == "HIDE") {
            hideBubble()
        }
        return START_STICKY
    }

    private fun createBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.START or Gravity.TOP
        params.x = 0
        params.y = resources.displayMetrics.heightPixels / 2

        bubbleView = LayoutInflater.from(this).inflate(com.gamebooster.R.layout.overlay_floating_bubble, null)

        val bubbleContainer = bubbleView?.findViewById<FrameLayout>(com.gamebooster.R.id.bubble_container)
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                com.gamebooster.presentation.overlay.FloatingBubble(
                    onClick = { togglePanel() },
                    isPanelOpen = isPanelOpen
                )
            }
        }
        bubbleContainer?.addView(composeView)

        bubbleView?.setOnTouchListener { v, event ->
            handleBubbleTouch(v, event)
            true
        }

        windowManager?.addView(bubbleView!!, params)
    }

    private fun createPanel() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.END or Gravity.TOP
        params.x = 0
        params.y = 0

        panelView = LayoutInflater.from(this).inflate(com.gamebooster.R.layout.overlay_quick_panel, null)

        val panelContainer = panelView?.findViewById<FrameLayout>(com.gamebooster.R.id.panel_container)
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                OverlayView(
                    viewModel = overlayViewModel,
                    onClose = { closePanel() }
                )
            }
        }
        panelContainer?.addView(composeView)

        // Initially hidden
        panelView?.visibility = View.GONE
    }

    private fun handleBubbleTouch(view: View, event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = params.x
                initialY = params.y
                lastTouchX = event.rawX
                lastTouchY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - lastTouchX).toInt()
                val dy = (event.rawY - lastTouchY).toInt()

                params.x = (initialX + dx).coerceIn(0, resources.displayMetrics.widthPixels - view.width)
                params.y = (initialY + dy).coerceIn(0, resources.displayMetrics.heightPixels - view.height)

                windowManager?.updateViewLayout(view, params)
                return true
            }
            MotionEvent.ACTION_UP -> {
                // Snap to nearest edge
                snapToEdge(view)
                // Check if it was a tap (minimal movement)
                val moveDistance = Math.hypot((event.rawX - lastTouchX).toDouble(), (event.rawY - lastTouchY).toDouble())
                if (moveDistance < 20) {
                    togglePanel()
                }
                return true
            }
        }
        return false
    }

    private val params: WindowManager.LayoutParams
        get() = bubbleView?.layoutParams as? WindowManager.LayoutParams
            ?: WindowManager.LayoutParams()

    private fun snapToEdge(view: View) {
        val params = this.params
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val centerX = params.x + view.width / 2
        val centerY = params.y + view.height / 2

        // Determine closest edge
        val distToLeft = centerX
        val distToRight = screenWidth - centerX
        val distToTop = centerY
        val distToBottom = screenHeight - centerY

        val minDist = minOf(distToLeft, distToRight, distToTop, distToBottom)

        when (minDist) {
            distToLeft -> params.x = 0
            distToRight -> params.x = screenWidth - view.width
            distToTop -> params.y = 0
            distToBottom -> params.y = screenHeight - view.height
        }

        // Keep Y within safe bounds for left/right snap
        if (minDist == distToLeft || minDist == distToRight) {
            params.y = params.y.coerceIn(0, screenHeight - view.height)
        }

        windowManager?.updateViewLayout(view, params)
    }

    private fun togglePanel() {
        isPanelOpen = !isPanelOpen
        if (isPanelOpen) {
            openPanel()
        } else {
            closePanel()
        }
    }

    private fun openPanel() {
        panelView?.visibility = View.VISIBLE
        // Animate panel in
        panelView?.alpha = 0f
        panelView?.animate()?.alpha(1f)?.setDuration(200)?.start()
        bubbleView?.animate()?.scaleX(0f)?.scaleY(0f)?.setDuration(150)?.start()
    }

    private fun closePanel() {
        panelView?.animate()?.alpha(0f)?.setDuration(150)?.withEndAction {
            panelView?.visibility = View.GONE
        }?.start()
        bubbleView?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(200)?.start()
    }

    private fun showBubble() {
        bubbleView?.visibility = View.VISIBLE
    }

    private fun hideBubble() {
        bubbleView?.visibility = View.GONE
        closePanel()
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_DESTROY)

        if (bubbleView != null) {
            windowManager?.removeView(bubbleView)
            bubbleView = null
        }
        if (panelView != null) {
            windowManager?.removeView(panelView)
            panelView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}