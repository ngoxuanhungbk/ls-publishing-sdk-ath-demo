package com.leansoft.leansoftpublishingsdk.utils

import android.content.res.Resources

fun Float.toPx(): Float {
    return this * Resources.getSystem().displayMetrics.density
}