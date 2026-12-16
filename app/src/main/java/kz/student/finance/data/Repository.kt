package kz.student.finance.data

import android.content.Context
import com.google.gson.Gson

/**
 * Хранение операций на телефоне: список превращается в строку JSON (Gson)
 * и записывается в SharedPreferences. При запуске читается обратно.
 */
class Repository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("finance", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<Transaction> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            gson.fromJson(json, Array<Transaction>::class.java).toList()
        } catch (e: Exception) {
            emptyList() // повреждённые данные не должны ронять приложение
        }
    }

    fun save(list: List<Transaction>) {
        prefs.edit().putString(KEY, gson.toJson(list)).apply()
    }

    private companion object {
        const val KEY = "transactions"
    }
}
