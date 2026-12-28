package io.github.vollab0.currencyconverter

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import java.text.Normalizer

/** Lets the user choose and order the displayed currencies. */
class EditCurrenciesActivity : Activity() {

    private sealed interface Item {
        data class Title(val textRes: Int) : Item
        data class Selected(val currency: Currency, val isFirst: Boolean) : Item
        data class Available(val currency: Currency) : Item
    }

    private lateinit var store: Store
    private var items = emptyList<Item>()
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)
        store = Store(this)
        findViewById<View>(R.id.root).padForSystemBars(top = true)
        findViewById<View>(R.id.back).setOnClickListener { finish() }
        findViewById<EditText>(R.id.search).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable) {
                query = text.toString()
                reload()
            }
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) = Unit
        })
        findViewById<ListView>(R.id.list).adapter = adapter
        reload()
    }

    override fun onStop() {
        ConverterWidget.updateAll(this)
        super.onStop()
    }

    private fun reload() {
        val selected = store.selected
        val rates = store.rates
        val needle = query.normalized()
        val matches = Currencies.all.filter {
            it.code !in selected &&
                (rates == null || it.code in rates) &&
                (needle in it.code.normalized() || needle in it.displayName.normalized())
        }
        items = buildList {
            if (needle.isEmpty()) {
                add(Item.Title(R.string.shown_currencies))
                selected.forEachIndexed { index, code ->
                    Currencies.find(code)?.let { add(Item.Selected(it, index == 0)) }
                }
            }
            add(Item.Title(if (matches.isEmpty()) R.string.no_match else R.string.add_currency))
            matches.forEach { add(Item.Available(it)) }
        }
        adapter.notifyDataSetChanged()
    }

    private fun change(transform: MutableList<String>.() -> Unit) {
        store.updateSelection(store.selected.toMutableList().apply(transform))
        reload()
    }

    private val adapter = object : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(position: Int) = items[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getViewTypeCount() = 2
        override fun getItemViewType(position: Int) = if (items[position] is Item.Title) 0 else 1
        override fun areAllItemsEnabled() = false
        override fun isEnabled(position: Int) = false

        override fun getView(position: Int, recycled: View?, parent: ViewGroup): View {
            val item = items[position]
            val layout = if (item is Item.Title) R.layout.row_edit_title else R.layout.row_edit
            val view = recycled ?: layoutInflater.inflate(layout, parent, false)
            when (item) {
                is Item.Title -> (view as TextView).setText(item.textRes)
                is Item.Selected -> bindSelected(view, item)
                is Item.Available -> bindAvailable(view, item.currency)
            }
            return view
        }
    }

    private fun bindSelected(view: View, item: Item.Selected) {
        val code = item.currency.code
        bindCurrency(view, item.currency)
        view.setOnClickListener(null)
        view.isClickable = false
        view.findViewById<View>(R.id.move_up).apply {
            visibility = if (item.isFirst) View.INVISIBLE else View.VISIBLE
            contentDescription = getString(R.string.move_up, item.currency.displayName)
            setOnClickListener {
                change {
                    val index = indexOf(code)
                    if (index > 0) add(index - 1, removeAt(index))
                }
            }
        }
        view.findViewById<ImageView>(R.id.toggle).apply {
            visibility = if (store.selected.size > 1) View.VISIBLE else View.INVISIBLE
            setImageResource(R.drawable.ic_close)
            contentDescription = getString(R.string.remove, item.currency.displayName)
            setOnClickListener { change { if (size > 1) remove(code) } }
        }
    }

    private fun bindAvailable(view: View, currency: Currency) {
        bindCurrency(view, currency)
        val add = View.OnClickListener { change { if (currency.code !in this) add(currency.code) } }
        view.setOnClickListener(add)
        view.findViewById<View>(R.id.move_up).visibility = View.GONE
        view.findViewById<ImageView>(R.id.toggle).apply {
            visibility = View.VISIBLE
            setImageResource(R.drawable.ic_add)
            contentDescription = getString(R.string.add, currency.displayName)
            setOnClickListener(add)
        }
    }

    private fun bindCurrency(view: View, currency: Currency) {
        view.findViewById<ImageView>(R.id.row_flag).setImageResource(currency.flagRes)
        view.findViewById<TextView>(R.id.row_code).text = currency.code
        view.findViewById<TextView>(R.id.row_detail).text = currency.displayName
    }

    /** Lowercase without accents, so that "cordoba" finds "Córdoba". */
    private fun String.normalized(): String =
        Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
            .replace('đ', 'd')
}
