package com.example.eye

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * WebView, который рендерит HTML-глаз и принимает touch-события.
 * Работает внутри WallpaperService.Engine.
 */
class EyeWebView(context: Context) {

    private var webView: WebView? = null
    private var surfaceHolder: SurfaceHolder? = null
    private val handler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    fun attachToSurface(holder: SurfaceHolder) {
        surfaceHolder = holder
        holder.setFormat(PixelFormat.RGBA_8888)

        handler.post {
            val wv = WebView(context)
            wv.settings.javaScriptEnabled = true
            wv.settings.domStorageEnabled = true
            wv.setBackgroundColor(0xFF000000.toInt())
            wv.webViewClient = WebViewClient()

            // Загружаем HTML из assets
            wv.loadUrl("file:///android_asset/eye.html")

            webView = wv
        }
    }

    fun detach() {
        handler.post {
            webView?.destroy()
            webView = null
        }
    }

    fun setVisible(visible: Boolean) {
        handler.post {
            webView?.visibility = if (visible) android.view.View.VISIBLE else android.view.View.INVISIBLE
        }
    }

    /**
     * Пробрасываем touch в JS: window.dispatchEvent(new TouchEvent(...))
     * Проще всего — через evaluateJavascript с координатами.
     */
    fun handleTouch(event: MotionEvent) {
        handler.post {
            val wv = webView ?: return@post
            val action = when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> "down"
                MotionEvent.ACTION_MOVE -> "move"
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> "up"
                else -> return@post
            }
            val x = event.x
            val y = event.y
            val js = "window.__eyeTouch && window.__eyeTouch('$action', $x, $y);"
            wv.evaluateJavascript(js, null)
        }
    }
}
