package com.cozybitsksr.peechekasach.data

import android.content.Context
import com.cozybitsksr.peechekasach.domain.DictionaryEntry
import org.json.JSONObject

object DictionaryRepository {
    fun loadEntries(context: Context): List<DictionaryEntry> {
        return try {
            val raw = context.assets.open("ingredients_hi_en.json").bufferedReader().use { it.readText() }
            val arr = JSONObject(raw).optJSONArray("entries") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kwArr = o.optJSONArray("keywords")
                    val keywords = buildList {
                        if (kwArr != null) {
                            for (j in 0 until kwArr.length()) add(kwArr.getString(j))
                        }
                    }
                    add(
                        DictionaryEntry(
                            id = o.optString("id"),
                            keywords = keywords,
                            nameHi = o.optString("nameHi"),
                            nameEn = o.optString("nameEn"),
                            severity = o.optString("severity", "neutral"),
                            noteHi = o.optString("noteHi"),
                            noteEn = o.optString("noteEn"),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
