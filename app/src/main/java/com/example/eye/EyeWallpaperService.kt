package com.example.eye

import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class EyeWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine {
        return EyeEngine()
    }

    private inner class EyeEngine : Engine() {
        private var webView: EyeWebView? = null

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            webView = EyeWebView(this@EyeWallpaperService)
            webView?.attachToSurface(holder)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            webView?.detach()
            webView = null
        }

        override fun onTouchEvent(event: android.view.MotionEvent) {
            super.onTouchEvent(event)
            webView?.handleTouch(event)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            webView?.setVisible(visible)
        }
    }
}
