package com.example.kpudatapemilih

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class MenuAdapter(
    private val context: Context,
    private val icons: Array<String>,
    private val menus: Array<String>
) : BaseAdapter() {

    override fun getCount(): Int = menus.size

    override fun getItem(position: Int): Any = menus[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_menu, parent, false)

        val tvIcon = view.findViewById<TextView>(R.id.tvIcon)
        val tvMenu = view.findViewById<TextView>(R.id.tvMenu)

        tvIcon.text = icons[position]
        tvMenu.text = menus[position]

        return view
    }
}