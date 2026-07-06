package com.leansoft.leansoftpublishingsdk.utils

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

object LocaleUtils {
    fun getString(context: Context, @StringRes resId: Int, lang: String): String {
        val locale = Locale(lang)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        val localizedContext = context.createConfigurationContext(config)
        return localizedContext.resources.getString(resId)
    }
}