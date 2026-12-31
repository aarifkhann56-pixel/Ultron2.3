package com.ultron.ai.models

import android.view.View
import android.widget.AdapterView

object ModelEngine {
    val models = listOf("JARVIS", "VENOM", "ULTRON", "SCARLET", "HAYAT")
    var activeModel: String = "ULTRON"

    fun listener(onSelected: (String) -> Unit) =
        object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                models.getOrNull(position)?.let(onSelected)
            }
        }
}
