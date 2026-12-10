package com.guruprasad.mngexpense.util

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/**
 * Text from strings.xml for code outside the screens (names of built-in categories, schedule
 * text, notifications, the widget, exports). Screens use stringResource() instead.
 *
 * Reads the app's resources on every call, so it follows a change of language. Unit tests
 * install their own [Source] that reads the real English strings.xml.
 */
object AppText {
    interface Source {
        fun string(@StringRes id: Int, args: Array<out Any>): String
        fun plural(@PluralsRes id: Int, count: Int, args: Array<out Any>): String
    }

    @Volatile
    var source: Source? = null

    fun init(context: Context) {
        val app = context.applicationContext
        source = object : Source {
            override fun string(id: Int, args: Array<out Any>) =
                if (args.isEmpty()) app.resources.getString(id) else app.resources.getString(id, *args)

            override fun plural(id: Int, count: Int, args: Array<out Any>) =
                app.resources.getQuantityString(id, count, *args)
        }
    }

    private val current: Source get() = checkNotNull(source) { "AppText.init() not called" }

    fun get(@StringRes id: Int, vararg args: Any): String = current.string(id, args)

    /** [count] picks the form ("1 expense" / "3 expenses"); [args] fill the text (often the count). */
    fun plural(@PluralsRes id: Int, count: Int, vararg args: Any): String = current.plural(id, count, args)
}
