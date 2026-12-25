package com.kavelmotion.editor.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.kavelmotion.editor.R
import com.kavelmotion.editor.effects.EffectsCatalog
import com.kavelmotion.editor.export.ExportConfig
import com.kavelmotion.editor.model.ProjectItem
import com.kavelmotion.editor.model.ProjectStorage
import com.kavelmotion.editor.model.TimelineLayer
import java.util.Locale

class EditorActivity : AppCompatActivity() {

    private lateinit var storage: ProjectStorage
    private lateinit var project: ProjectItem
    private lateinit var tvBlankCanvas: TextView
    private lateinit var ivPreviewLayer: ImageView
    private lateinit var tvTimelineInfo: TextView
    private lateinit var layerTracksList: LinearLayout

    private var pendingLayerType: String = "MEDIA"

    private val pickMediaLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            addLayerFromUri(uri, pendingLayerType)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        storage = ProjectStorage(this)
        val projectId = intent.getStringExtra("EXTRA_PROJECT_ID") ?: ""
        project = storage.loadProjects().find { it.id == projectId }
            ?: ProjectItem(name = "Dự án mới")

        findViewById<TextView>(R.id.tvEditorTitle).text = project.name
        tvBlankCanvas = findViewById(R.id.tvBlankCanvas)
        ivPreviewLayer = findViewById(R.id.ivPreviewLayer)
        tvTimelineInfo = findViewById(R.id.tvTimelineInfo)
        layerTracksList = findViewById(R.id.layerTracksList)

        findViewById<Button>(R.id.btnMedia).setOnClickListener {
            pendingLayerType = "MEDIA"
            pickMediaLauncher.launch("*/*")
        }

        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            pendingLayerType = "OVERLAY"
            pickMediaLauncher.launch("*/*")
        }

        findViewById<Button>(R.id.btnText).setOnClickListener {
            val layer = TimelineLayer(name = "Text #${project.layers.size + 1}", type = "TEXT")
            project.layers.add(layer)
            persistAndRender()
        }

        findViewById<Button>(R.id.btnKeyframe).setOnClickListener {
            if (project.layers.isEmpty()) {
                Toast.makeText(this, "Hãy thêm lớp trước khi gắn Keyframe", Toast.LENGTH_SHORT).show()
            } else {
                val top = project.layers.last()
                top.quadTopOffset = (top.quadTopOffset + 12f).coerceAtMost(60f)
                top.quadBottomOffset = (top.quadBottomOffset - 12f).coerceAtLeast(-60f)
                Toast.makeText(
                    this,
                    "Keyframe + Skill tứ giác dọc áp dụng cho ${top.name}",
                    Toast.LENGTH_SHORT
                ).show()
                persistAndRender()
            }
        }

        findViewById<Button>(R.id.btnShakeFlash).setOnClickListener {
            showEffectDialog("Giật / Chớp CapCut", EffectsCatalog.capCutShakeAndFlash.map { it.name })
        }

        findViewById<Button>(R.id.btnEffect).setOnClickListener {
            showEffectDialog(
                "Kho >100 Hiệu ứng (CapCut + Alight Motion)",
                EffectsCatalog.allEffects.map { "[${it.sourceStyle}] ${it.name}" }
            )
        }

        findViewById<Button>(R.id.btnFilter).setOnClickListener {
            val filters = listOf("LUT Điện ảnh", "LUT Rực rỡ", "LUT Lạnh", "Chỉnh màu tay")
            showEffectDialog("Bộ lọc & Chỉnh màu", filters)
        }

        findViewById<Button>(R.id.btnOpenExport).setOnClickListener {
            showExportDialog()
        }

        persistAndRender()
    }

    override fun onPause() {
        super.onPause()
        storage.upsertProject(project)
    }

    private fun addLayerFromUri(uri: Uri, type: String) {
        val index = project.layers.size + 1
        val layer = TimelineLayer(
            name = "$type #$index",
            type = type,
            uriString = uri.toString(),
            durationSec = 3.0f
        )
        project.layers.add(layer)
        if (project.thumbnailUri == null) {
            project.thumbnailUri = uri.toString()
        }
        persistAndRender()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun persistAndRender() {
        storage.upsertProject(project)
        layerTracksList.removeAllViews()

        if (project.layers.isEmpty()) {
            tvBlankCanvas.visibility = View.VISIBLE
            ivPreviewLayer.visibility = View.GONE
            tvTimelineInfo.text = "Timeline (0 lớp — Khung dựng trống)"
            return
        }

        tvBlankCanvas.visibility = View.GONE
        val latest = project.layers.last()
        if (!latest.uriString.isNullOrEmpty()) {
            ivPreviewLayer.visibility = View.VISIBLE
            try {
                ivPreviewLayer.setImageURI(Uri.parse(latest.uriString))
            } catch (_: Exception) {
                ivPreviewLayer.visibility = View.GONE
            }
        }

        tvTimelineInfo.text = "Timeline (${project.layers.size} lớp — Kéo 2 đầu đổi thời lượng)"

        val inflater = LayoutInflater.from(this)
        project.layers.forEach { layer ->
            val row = inflater.inflate(R.layout.item_timeline_layer, layerTracksList, false)
            val ivThumb = row.findViewById<ImageView>(R.id.ivLayerThumb)
            val tvName = row.findViewById<TextView>(R.id.tvLayerName)
            val tvDur = row.findViewById<TextView>(R.id.tvLayerDuration)
            val handleLeft = row.findViewById<View>(R.id.handleLeft)
            val handleRight = row.findViewById<View>(R.id.handleRight)

            tvName.text = if (layer.effectName != null) "${layer.name} • ${layer.effectName}" else layer.name
            tvDur.text = String.format(Locale.US, "%.1fs", layer.durationSec)

            if (!layer.uriString.isNullOrEmpty()) {
                try {
                    ivThumb.setImageURI(Uri.parse(layer.uriString))
                } catch (_: Exception) {
                    ivThumb.setImageResource(R.drawable.ic_media)
                }
            }

            var startX = 0f
            var initialDuration = layer.durationSec

            val dragListener = View.OnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        initialDuration = layer.durationSec
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaSec = (event.rawX - startX) / 80f
                        val updated = (initialDuration + deltaSec).coerceIn(0.2f, 30.0f)
                        layer.durationSec = updated
                        tvDur.text = String.format(Locale.US, "%.1fs", layer.durationSec)
                        storage.upsertProject(project)
                        true
                    }
                    else -> false
                }
            }

            handleLeft.setOnTouchListener(dragListener)
            handleRight.setOnTouchListener(dragListener)

            layerTracksList.addView(row)
        }
    }

    private fun showEffectDialog(title: String, options: List<String>) {
        if (project.layers.isEmpty()) {
            Toast.makeText(this, "Hãy thêm lớp trước khi áp dụng hiệu ứng", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(options.toTypedArray()) { _, which ->
                val chosen = options[which]
                project.layers.last().effectName = chosen
                persistAndRender()
                Toast.makeText(this, "Đã áp dụng: $chosen", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showExportDialog() {
        val resIndex = ExportConfig.resolutions.indexOf(project.exportResolution).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Xuất dự án (${ExportConfig.resolutions.first()} - ${ExportConfig.resolutions.last()}, 5 - 60 FPS)")
            .setSingleChoiceItems(ExportConfig.resolutions.toTypedArray(), resIndex) { dialog, which ->
                project.exportResolution = ExportConfig.resolutions[which]
                project.exportFps = 60
                project.exportFormat = "MP4"
                storage.upsertProject(project)
                Toast.makeText(
                    this,
                    "Sẵn sàng xuất ${project.exportResolution} • ${project.exportFps} FPS • ${project.exportFormat}",
                    Toast.LENGTH_LONG
                ).show()
                dialog.dismiss()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }
}
