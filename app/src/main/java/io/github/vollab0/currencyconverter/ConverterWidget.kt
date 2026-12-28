package io.github.vollab0.currencyconverter

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews

/** Le widget de l'écran d'accueil. */
class ConverterWidget : AppWidgetProvider() {

    override fun onEnabled(context: Context) = RefreshJob.schedule(context)

    override fun onDisabled(context: Context) = RefreshJob.cancel(context)

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        RefreshJob.schedule(context)
        ids.forEach { manager.updateAppWidget(it, render(context, manager, it)) }
        if (Store(context).rates == null) refresh(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, options: Bundle
    ) = manager.updateAppWidget(id, render(context, manager, id))

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) refresh(context) else super.onReceive(context, intent)
    }

    private fun refresh(context: Context) {
        val pending = goAsync()
        updateAll(context, refreshing = true)
        RatesApi.refresh(context) {
            updateAll(context)
            pending?.finish()
        }
    }

    companion object {
        private const val ACTION_REFRESH = "io.github.vollab0.currencyconverter.REFRESH"
        private const val HEADER_DP = 52
        private const val MIN_ROW_DP = 32

        fun updateAll(context: Context, refreshing: Boolean = false) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, ConverterWidget::class.java)).forEach {
                manager.updateAppWidget(it, render(context, manager, it, refreshing))
            }
        }

        private fun render(
            context: Context, manager: AppWidgetManager, id: Int, refreshing: Boolean = false
        ): RemoteViews {
            val store = Store(context)
            val rates = store.rates
            val active = store.active
            val amount = Calculator(store.expression).value()

            val views = RemoteViews(context.packageName, R.layout.widget)
            views.setTextViewText(
                R.id.widget_time,
                when {
                    refreshing -> "…"
                    rates == null -> context.getString(R.string.no_rates)
                    else -> Formats.clock(rates.fetchedAt)
                }
            )
            views.setImageViewResource(
                R.id.widget_dot,
                if (store.ratesAreFresh()) R.drawable.dot_fresh else R.drawable.dot_stale
            )
            views.setOnClickPendingIntent(R.id.widget_refresh, refreshIntent(context))
            views.setOnClickPendingIntent(android.R.id.background, openIntent(context, active))

            views.removeAllViews(R.id.widget_rows)
            val rows = visibleCodes(store.selected, active, capacity(manager, id))
            rows.forEachIndexed { index, code ->
                val currency = Currencies.find(code) ?: return@forEachIndexed
                val isActive = code == active
                val row = RemoteViews(
                    context.packageName,
                    if (isActive) R.layout.widget_row_active else R.layout.widget_row
                )
                val value = if (isActive) amount else amount?.let { rates?.convert(it, active, code) }
                row.setImageViewResource(R.id.row_flag, currency.flagRes)
                row.setTextViewText(R.id.row_code, code)
                row.setTextViewText(R.id.row_value, Formats.amount(value, currency.decimals))
                if (!isActive) {
                    val hasDivider = index < rows.lastIndex && rows[index + 1] != active
                    row.setViewVisibility(R.id.row_divider, if (hasDivider) View.VISIBLE else View.INVISIBLE)
                }
                row.setOnClickPendingIntent(R.id.row, openIntent(context, code))
                views.addView(R.id.widget_rows, row)
            }
            return views
        }

        /** Nombre de lignes lisibles dans la hauteur actuelle du widget (mode portrait). */
        private fun capacity(manager: AppWidgetManager, id: Int): Int {
            val height = manager.getAppWidgetOptions(id)
                .getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
            if (height <= 0) return 3
            return ((height - HEADER_DP) / MIN_ROW_DP).coerceAtLeast(1)
        }

        /** Garde l'ordre choisi, en s'assurant que la monnaie de saisie reste visible. */
        internal fun visibleCodes(selected: List<String>, active: String, capacity: Int): List<String> {
            val visible = selected.take(capacity)
            return if (active in visible) visible else visible.dropLast(1) + active
        }

        private fun refreshIntent(context: Context) = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, ConverterWidget::class.java).setAction(ACTION_REFRESH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        /** Ouvre le convertisseur avec [code] comme monnaie de saisie. */
        private fun openIntent(context: Context, code: String) = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java)
                .setData(Uri.fromParts("currency", code, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
