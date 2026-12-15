package ru.froggyweather

import android.content.Context

/**
 * Выбирает ближайшую подходящую оригинальную сцену из набора Google Weather Frog.
 * Имена файлов берутся из upstream-репозитория на этапе GitHub Actions.
 */
object ScenePicker {
    fun pick(context: Context, code: Int, day: Boolean): Int {
        val names = context.resources.getIdentifier("froggy_scene_map", "array", context.packageName)
        if (names == 0) return R.drawable.fallback
        val entries = context.resources.getStringArray(names)
        val wanted = when {
            code == 0 -> listOf(if(day) "sunny" else "clear", "clear", "sun")
            code in 1..3 -> listOf("cloud", "overcast", "partly")
            code in 45..48 -> listOf("fog", "mist")
            code in 51..67 || code in 80..82 -> listOf("rain", "shower")
            code in 71..77 || code in 85..86 -> listOf("snow", "flurr")
            code >= 95 -> listOf("thunder", "storm")
            else -> listOf("clear", "sunny")
        }
        val selected = entries.firstOrNull { entry -> wanted.any { entry.contains(it, true) } }
        if (selected != null) {
            val id = context.resources.getIdentifier(selected, "drawable", context.packageName)
            if (id != 0) return id
        }
        return R.drawable.fallback
    }
}
