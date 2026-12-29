package vn.so.chitieu.notifications

import android.content.Context
import vn.so.chitieu.demo.Category
import vn.so.chitieu.demo.Entry
import vn.so.chitieu.demo.EntryKind
import org.json.JSONObject
import java.time.LocalDate

/** A small, process-independent store for debug notification entries. */
internal class FixtureEntries(context: Context) {
    val preferences = context.getSharedPreferences("fixture-transfers", Context.MODE_PRIVATE)

    fun entries(): List<Entry> = preferences.all.mapNotNull { (key, value) ->
        if (key.startsWith(Prefix) && value is String && value != Removed) decode(value) else null
    }.sortedBy { it.id }

    fun receive(reference: String, pending: Entry): Entry? {
        val key = Prefix + reference
        if (preferences.contains(key)) return null
        val id = preferences.getLong(Sequence, 0L) - 1L
        val entry = pending.copy(id = id)
        return entry.takeIf {
            preferences.edit().putLong(Sequence, id).putString(key, encode(entry)).commit()
        }
    }

    fun classify(id: Long, category: Category): Boolean {
        val pending = entries().firstOrNull { it.id == id && it.pending } ?: return false
        return save(pending.copy(category = category))
    }

    fun save(entry: Entry): Boolean {
        val key = keyFor(entry.id) ?: return false
        return preferences.edit().putString(key, encode(entry)).commit()
    }

    fun remove(id: Long) {
        val key = keyFor(id) ?: return
        // Keep the reference so a replay cannot recreate a deleted entry.
        preferences.edit().putString(key, Removed).commit()
    }

    private fun keyFor(id: Long): String? = preferences.all.entries.firstOrNull { (key, value) ->
        key.startsWith(Prefix) && value is String && value != Removed && decode(value).id == id
    }?.key

    private fun encode(entry: Entry): String = JSONObject()
        .put("id", entry.id).put("amount", entry.amount).put("note", entry.note)
        .put("date", entry.date.toString()).put("category", entry.category?.name.orEmpty())
        .put("kind", entry.kind.name).put("fixture", entry.fromDemoNotification).toString()

    private fun decode(value: String): Entry = JSONObject(value).let { json ->
        Entry(json.getLong("id"), json.getLong("amount"), json.getString("note"), LocalDate.parse(json.getString("date")),
            Category.entries.firstOrNull { it.name == json.getString("category") },
            EntryKind.valueOf(json.getString("kind")), fromDemoNotification = json.optBoolean("fixture", true))
    }

    companion object {
        const val Prefix = "event:"
        private const val Sequence = "sequence"
        private const val Removed = "removed"
    }
}
