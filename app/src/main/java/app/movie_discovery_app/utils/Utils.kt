package app.movie_discovery_app.utils

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import app.movie_discovery_app.R

object Utils {

    fun slideUp(context: Context?, view: View) {
        val loadAnimation = AnimationUtils.loadAnimation(context, R.anim.bottom_up)
        view.visibility = View.VISIBLE
        view.startAnimation(loadAnimation)
    }
}