package com.example.assignment1.utilities

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

class SignalManager private constructor(context: Context) {

    private val context: Context = context.applicationContext

    enum class ToastLength(val length: Int) {
        SHORT(Toast.LENGTH_SHORT),
        LONG(Toast.LENGTH_LONG)
    }

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context): SignalManager {
            return instance ?: synchronized(this) {
                instance ?: SignalManager(context).also {
                    instance = it
                }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized before use."
            )
        }
    }

    fun toast(text: String, duration: ToastLength) {
        Toast
            .makeText(
                context,
                text,
                duration.length
            )
            .show()
    }

    fun vibrate() {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager

                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(
                    Context.VIBRATOR_SERVICE
                ) as Vibrator
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val oneShotVibrationEffect =
                VibrationEffect.createOneShot(
                    200L,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )

            vibrator.vibrate(oneShotVibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200L)
        }
    }
}
