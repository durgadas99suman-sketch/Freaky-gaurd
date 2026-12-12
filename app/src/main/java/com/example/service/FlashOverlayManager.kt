package com.example.service

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator

class FlashOverlayManager(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    fun triggerWhiteFlash() {
        if (!canDrawOverlays()) return
        mainHandler.post {
            showOverlayFlashOnMainThread()
        }
    }

    private fun showOverlayFlashOnMainThread() {
        if (!canDrawOverlays()) return
        val overlayView = View(context).apply {
            setBackgroundColor(Color.WHITE)
            alpha = 0.98f
        }

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )

        val attached = try {
            windowManager.addView(overlayView, params)
            true
        } catch (_: Exception) {
            false
        }
        if (!attached) return

        ValueAnimator.ofFloat(0.98f, 0f).apply {
            duration = 380L
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener { anim ->
                overlayView.alpha = anim.animatedValue as Float
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    removeSafely(overlayView)
                }

                override fun onAnimationCancel(animation: Animator) {
                    removeSafely(overlayView)
                }
            })
            start()
        }
    }

    private fun removeSafely(view: View) {
        try {
            if (view.isAttachedToWindow) {
                windowManager.removeViewImmediate(view)
            }
        } catch (_: Exception) {
        }
    }
}
