package com.kavelmotion.editor.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class TimelineLayer(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var type: String, // MEDIA, OVERLAY, TEXT, AUDIO
    var uriString: String? = null,
    var durationSec: Float = 3.0f,
    var quadTopOffset: Float = 0f,
    var quadBottomOffset: Float = 0f,
    var effectName: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("type", type)
        put("uriString", uriString ?: "")
        put("durationSec", durationSec.toDouble())
        put("quadTopOffset", quadTopOffset.toDouble())
        put("quadBottomOffset", quadBottomOffset.toDouble())
        put("effectName", effectName ?: "")
    }

    companion object {
        fun fromJson(obj: JSONObject): TimelineLayer = TimelineLayer(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name", "Layer"),
            type = obj.optString("type", "MEDIA"),
            uriString = obj.optString("uriString", "").ifEmpty { null },
            durationSec = obj.optDouble("durationSec", 3.0).toFloat(),
            quadTopOffset = obj.optDouble("quadTopOffset", 0.0).toFloat(),
            quadBottomOffset = obj.optDouble("quadBottomOffset", 0.0).toFloat(),
            effectName = obj.optString("effectName", "").ifEmpty { null }
        )
    }
}

data class ProjectItem(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var thumbnailUri: String? = null,
    val layers: MutableList<TimelineLayer> = mutableListOf(),
    var exportResolution: String = "1080p",
    var exportFps: Int = 30,
    var exportFormat: String = "MP4"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("thumbnailUri", thumbnailUri ?: "")
        put("exportResolution", exportResolution)
        put("exportFps", exportFps)
        put("exportFormat", exportFormat)
        val arr = JSONArray()
        layers.forEach { arr.put(it.toJson()) }
        put("layers", arr)
    }

    fun copyProject(newName: String): ProjectItem {
        val copiedLayers = layers.map {
            it.copy(id = UUID.randomUUID().toString())
        }.toMutableList()
        return ProjectItem(
            id = UUID.randomUUID().toString(),
            name = newName,
            thumbnailUri = thumbnailUri,
            layers = copiedLayers,
            exportResolution = exportResolution,
            exportFps = exportFps,
            exportFormat = exportFormat
        )
    }

    companion object {
        fun fromJson(obj: JSONObject): ProjectItem {
            val item = ProjectItem(
                id = obj.optString("id", UUID.randomUUID().toString()),
                name = obj.optString("name", "Dự án mới"),
                thumbnailUri = obj.optString("thumbnailUri", "").ifEmpty { null },
                exportResolution = obj.optString("exportResolution", "1080p"),
                exportFps = obj.optInt("exportFps", 30),
                exportFormat = obj.optString("exportFormat", "MP4")
            )
            val arr = obj.optJSONArray("layers") ?: JSONArray()
            for (i in 0 until arr.length()) {
                item.layers.add(TimelineLayer.fromJson(arr.getJSONObject(i)))
            }
            return item
        }
    }
}
