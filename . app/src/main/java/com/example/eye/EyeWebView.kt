package com.example.eye

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

class EyeWebView(private val context: Context) {

    private var webView: WebView? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var presentation: android.app.Presentation? = null
    private val handler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    fun attachToSurface(holder: SurfaceHolder) {
        holder.setFormat(PixelFormat.RGBA_8888)
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

        handler.post {
            val wv = WebView(context)
            wv.settings.javaScriptEnabled = true
            wv.settings.domStorageEnabled = true
            wv.setBackgroundColor(0xFF000000.toInt())
            wv.webViewClient = WebViewClient()
            wv.loadUrl("file:///android_asset/eye.html")
            webView = wv

            val w = holder.surfaceFrame.width().coerceAtLeast(1)
            val h = holder.surfaceFrame.height().coerceAtLeast(1)

            virtualDisplay = dm.createVirtualDisplay(
                "EyeWallpaper",
                w, h, context.resources.displayMetrics.densityDpi,
                holder.surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_PUBLIC
            )

            val display: Display = virtualDisplay!!.display
            presentation = object : android.app.Presentation(context, display) {
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    val root = FrameLayout(context)
                    root.addView(wv, FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    ))
                    setContentView(root)
                }
            }
            presentation?.show()
        }
    }

    fun detach() {
        handler.post {
            presentation?.dismiss()
            presentation = null
            virtualDisplay?.release()
            virtualDisplay = null
            webView?.destroy()
            webView = null
        }
    }

    fun setVisible(visible: Boolean) {
        handler.post {
            webView?.visibility = if (visible) android.view.View.VISIBLE else android.view.View.INVISIBLE
        }
    }

    fun handleTouch(event: MotionEvent) {
        handler.post {
            val wv = webView ?: return@post
            val action = when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> "down"
                MotionEvent.ACTION_MOVE -> "move"
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> "up"
                else -> return@post
            }
            val js = "window.__eyeTouch && window.__eyeTouch('$action', ${event.x}, ${event.y});"
            wv.evaluateJavascript(js, null)
        }
    }
}
