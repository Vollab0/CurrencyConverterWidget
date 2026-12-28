package io.github.vollab0.currencyconverter

import android.os.Build
import android.view.View
import android.view.WindowInsets

/** Ajoute aux marges de la vue la place prise par les barres système et le clavier. */
fun View.padForSystemBars(top: Boolean) {
    val baseTop = paddingTop
    val baseBottom = paddingBottom
    setOnApplyWindowInsetsListener { view, insets ->
        val topInset: Int
        val bottomInset: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            topInset = bars.top
            bottomInset = bars.bottom
        } else {
            @Suppress("DEPRECATION")
            topInset = insets.systemWindowInsetTop
            @Suppress("DEPRECATION")
            bottomInset = insets.systemWindowInsetBottom
        }
        view.setPadding(
            view.paddingLeft, baseTop + if (top) topInset else 0,
            view.paddingRight, baseBottom + bottomInset
        )
        insets
    }
}
