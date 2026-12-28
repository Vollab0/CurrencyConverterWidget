package io.github.vollab0.currencyconverter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import java.math.BigDecimal

/** Le convertisseur, affiché en panneau par-dessus l'écran d'accueil. */
class MainActivity : Activity() {

    private lateinit var store: Store
    private lateinit var calculator: Calculator
    private lateinit var sheet: View
    private lateinit var rows: ViewGroup

    private var rates: Rates? = null
    private var active = ""
    private var refreshing = false
    private var closing = false

    private val handler = Handler(Looper.getMainLooper())
    private val clockTick = object : Runnable {
        override fun run() {
            renderStatus()
            handler.postDelayed(this, 30_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = Store(this)
        sheet = findViewById(R.id.sheet)
        rows = findViewById(R.id.rows)
        rates = store.rates
        active = store.active
        calculator = Calculator(
            store.expression,
            replaceOnInput = savedInstanceState?.getBoolean(KEY_REPLACE) ?: true
        )

        sheet.padForSystemBars(top = false)
        findViewById<View>(R.id.scrim).setOnClickListener { close() }
        findViewById<View>(R.id.status).setOnClickListener { refresh() }
        findViewById<View>(R.id.edit).setOnClickListener {
            startActivity(Intent(this, EditCurrenciesActivity::class.java))
        }
        bindKeypad()
        bindDragToClose()
        if (savedInstanceState == null) {
            slideIn()
            activateFrom(intent)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_REPLACE, calculator.replaceOnInput)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        activateFrom(intent)
        render()
    }

    override fun onStart() {
        super.onStart()
        // La liste a pu changer dans l'écran de modification.
        if (active !in store.selected) activate(store.active)
        render()
        handler.post(clockTick)
        val age = System.currentTimeMillis() - (rates?.fetchedAt ?: 0)
        if (age !in 0..AUTO_REFRESH_AFTER_MS) refresh()
    }

    override fun onStop() {
        handler.removeCallbacks(clockTick)
        save()
        super.onStop()
    }

    // region Saisie

    private fun bindKeypad() {
        val digits = mapOf(
            R.id.key_0 to "0", R.id.key_1 to "1", R.id.key_2 to "2", R.id.key_3 to "3",
            R.id.key_4 to "4", R.id.key_5 to "5", R.id.key_6 to "6", R.id.key_7 to "7",
            R.id.key_8 to "8", R.id.key_9 to "9", R.id.key_000 to "000",
        )
        digits.forEach { (id, value) -> onKey(id) { calculator.digits(value) } }
        onKey(R.id.key_decimal) { calculator.decimalPoint() }
        onKey(R.id.key_add) { calculator.operator('+') }
        onKey(R.id.key_subtract) { calculator.operator('-') }
        onKey(R.id.key_multiply) { calculator.operator('*') }
        onKey(R.id.key_divide) { calculator.operator('/') }
        onKey(R.id.key_equals) { calculator.evaluate(Currencies.decimalsOf(active)) }
        onKey(R.id.key_clear) { calculator.clear() }
        onKey(R.id.key_backspace) { calculator.backspace() }
        findViewById<View>(R.id.key_backspace).setOnLongClickListener {
            calculator.clear()
            render()
            true
        }
        onKey(R.id.key_done) {
            calculator.evaluate(Currencies.decimalsOf(active))
            close()
        }
    }

    private fun onKey(id: Int, action: () -> Unit) {
        findViewById<View>(id).setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            action()
            render()
        }
    }

    private fun activateFrom(intent: Intent) {
        val code = intent.data?.schemeSpecificPart ?: return
        if (code in store.selected) activate(code)
    }

    /** Change la monnaie de saisie en gardant la valeur : 100 EUR devient son équivalent. */
    private fun activate(code: String) {
        if (code == active) return
        val converted = calculator.value()?.let { rates?.convert(it, active, code) }
        if (converted != null) calculator.set(converted, Currencies.decimalsOf(code))
        calculator.replaceOnInput = true
        active = code
    }

    private fun save() {
        store.active = active
        store.expression = calculator.expression
        ConverterWidget.updateAll(this)
    }

    // endregion

    // region Affichage

    private fun render() {
        val amount = calculator.value()
        val inflater = LayoutInflater.from(this)
        val codes = store.selected
        rows.removeAllViews()
        codes.forEachIndexed { index, code ->
            val currency = Currencies.find(code) ?: return@forEachIndexed
            val isActive = code == active
            val layout = if (isActive) R.layout.row_converter_active else R.layout.row_converter
            val row = inflater.inflate(layout, rows, false)
            row.findViewById<ImageView>(R.id.row_flag).setImageResource(currency.flagRes)
            row.findViewById<TextView>(R.id.row_code).text = code
            val value = row.findViewById<TextView>(R.id.row_value)
            val detail = row.findViewById<TextView>(R.id.row_detail)
            if (isActive) {
                detail.text = currency.displayName
                value.text = Formats.expression(calculator.expression)
                value.textSize = when (value.text.length) {
                    in 0..9 -> 34f
                    in 10..13 -> 26f
                    else -> 20f
                }
                value.setBackgroundResource(if (calculator.replaceOnInput) R.drawable.bg_selected_value else 0)
            } else {
                detail.text = rates?.convert(BigDecimal.ONE, code, active)
                    ?.let { "1 $code = ${Formats.rate(it)} $active" }
                    ?: currency.displayName
                value.text = Formats.amount(amount?.let { rates?.convert(it, active, code) }, currency.decimals)
                val hasDivider = index < codes.lastIndex && codes[index + 1] != active
                row.findViewById<View>(R.id.row_divider).visibility =
                    if (hasDivider) View.VISIBLE else View.INVISIBLE
                row.setOnClickListener {
                    activate(code)
                    render()
                }
            }
            rows.addView(row)
        }
        renderStatus()
    }

    private fun renderStatus() {
        val current = rates
        findViewById<TextView>(R.id.status_text).text = when {
            refreshing -> getString(R.string.refreshing)
            current == null -> getString(R.string.offline_no_rates)
            store.lastRefreshSucceeded -> getString(R.string.live, Formats.age(current.fetchedAt))
            else -> getString(R.string.offline, Formats.age(current.fetchedAt))
        }
        findViewById<ImageView>(R.id.status_dot).setImageResource(
            if (store.ratesAreFresh()) R.drawable.dot_fresh else R.drawable.dot_stale
        )
    }

    private fun refresh() {
        if (refreshing) return
        refreshing = true
        renderStatus()
        val appContext = applicationContext
        RatesApi.refresh(appContext) {
            ConverterWidget.updateAll(appContext)
            runOnUiThread {
                refreshing = false
                if (!isDestroyed) {
                    rates = store.rates
                    render()
                }
            }
        }
    }

    // endregion

    // region Panneau

    private fun slideIn() {
        sheet.translationY = resources.displayMetrics.heightPixels.toFloat()
        sheet.post {
            sheet.translationY = sheet.height.toFloat()
            sheet.animate().translationY(0f).setDuration(ANIMATION_MS).start()
        }
    }

    private fun close() {
        if (closing) return
        closing = true
        sheet.animate().translationY(sheet.height.toFloat()).setDuration(ANIMATION_MS)
            .withEndAction { finish() }.start()
    }

    /** Glisser l'en-tête vers le bas ferme le panneau. */
    @SuppressLint("ClickableViewAccessibility")
    private fun bindDragToClose() {
        var startY = 0f
        findViewById<View>(R.id.header).setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> startY = event.rawY
                MotionEvent.ACTION_MOVE ->
                    sheet.translationY = (event.rawY - startY).coerceAtLeast(0f)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    if (sheet.translationY > sheet.height / 5f) close()
                    else sheet.animate().translationY(0f).setDuration(ANIMATION_MS).start()
            }
            true
        }
    }

    // endregion

    private companion object {
        const val KEY_REPLACE = "replaceOnInput"
        const val AUTO_REFRESH_AFTER_MS = 5 * 60 * 1000L
        const val ANIMATION_MS = 180L
    }
}
