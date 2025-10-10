package app.movie_discovery_app.utils

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import app.movie_discovery_app.R
import java.util.Locale
import kotlin.math.floor

object Utils {

    // slide up a view with animation=======================
    fun slideUp(context: Context?, view: View) {
        val loadAnimation = AnimationUtils.loadAnimation(context, R.anim.bottom_up)
        view.visibility = View.VISIBLE
        view.startAnimation(loadAnimation)
    }

    // make a well formatted String for large numbers
    @SuppressLint("DefaultLocale")
    fun largeNumberFormat(number: Int): String {
        val B = 1000000000.00
        val M = 1000000.00
        val K = 1000.00
        val coinFloat = number.toFloat()
        return when {
            coinFloat >= B -> String.format("%.2f", floor(coinFloat / B * 100) / 100) + "B"
            coinFloat >= M -> String.format("%.2f", floor(coinFloat / M * 100) / 100) + "M"
            coinFloat >= K -> String.format("%.2f", floor(coinFloat / K * 100) / 100) + "K"
            else -> "$number"
        }
    }

    // Show toast===================================
    fun showShortToast(context: Context, message: String){
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun getCountryName(countryCode: String): String {
        return try {
            val locale = Locale.Builder()
                .setRegion(countryCode.uppercase())
                .build()
            locale.displayCountry
        } catch (e: Exception) {
            countryCode // Return original code if not found
        }
    }
}