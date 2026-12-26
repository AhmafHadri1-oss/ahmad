package sa.ahmed.avalon

import android.content.res.AssetManager
import org.json.JSONArray

internal data class DtcDescription(
    val category: String,
    val system: String,
    val title: String,
    val description: String,
    val symptoms: String,
    val causes: String,
    val steps: String
)

internal object DtcDatabaseAr {
    fun load(assets: AssetManager): Map<String, DtcDescription> {
        val json = assets.open("dtc_codes_ar.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val records = JSONArray(json)
        val descriptions = linkedMapOf<String, DtcDescription>()

        for (index in 0 until records.length()) {
            val record = records.getJSONObject(index)
            val code = record.getString("code").uppercase()
            require(Regex("[PCBU][0-9A-F]{4}").matches(code)) {
                "Invalid DTC code in bundled database: $code"
            }
            val description = DtcDescription(
                category = record.getString("category"),
                system = record.getString("system"),
                title = record.getString("title"),
                description = record.getString("description"),
                symptoms = record.getString("symptoms"),
                causes = record.getString("causes"),
                steps = record.getString("steps")
            )
            require(descriptions.put(code, description) == null) {
                "Duplicate DTC code in bundled database: $code"
            }
        }
        return descriptions
    }
}
