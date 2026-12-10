package com.guruprasad.mngexpense.util

import com.guruprasad.mngexpense.R
import org.w3c.dom.Element
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Lets unit tests use [AppText] without a phone: reads the real English strings.xml, so tests
 * check the text users see.
 */
object TestText {
    private val file = listOf("src/main/res/values/strings.xml", "app/src/main/res/values/strings.xml")
        .map(::File).first { it.exists() }

    private val doc by lazy { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement }

    private fun unescape(s: String) = s.trim().replace("\\'", "'").replace("\\\"", "\"").replace("\\n", "\n")
        .replace(Regex("""^\\([@?])"""), "$1")

    private val strings: Map<String, String> by lazy {
        val nodes = doc.getElementsByTagName("string")
        (0 until nodes.length).associate { i ->
            val e = nodes.item(i) as Element
            e.getAttribute("name") to unescape(e.textContent)
        }
    }

    private val plurals: Map<String, Map<String, String>> by lazy {
        val nodes = doc.getElementsByTagName("plurals")
        (0 until nodes.length).associate { i ->
            val e = nodes.item(i) as Element
            val items = e.getElementsByTagName("item")
            e.getAttribute("name") to (0 until items.length).associate { j ->
                val it = items.item(j) as Element
                it.getAttribute("quantity") to unescape(it.textContent)
            }
        }
    }

    private fun nameOf(cls: Class<*>, id: Int): String =
        cls.fields.first { it.getInt(null) == id }.name

    private fun format(text: String, args: Array<out Any>) =
        if (args.isEmpty()) text else String.format(Locale.ENGLISH, text, *args)

    fun install() {
        AppText.source = object : AppText.Source {
            override fun string(id: Int, args: Array<out Any>) =
                format(strings.getValue(nameOf(R.string::class.java, id)), args)

            override fun plural(id: Int, count: Int, args: Array<out Any>): String {
                val forms = plurals.getValue(nameOf(R.plurals::class.java, id))
                return format(forms.getValue(if (count == 1) "one" else "other"), args)
            }
        }
    }
}
