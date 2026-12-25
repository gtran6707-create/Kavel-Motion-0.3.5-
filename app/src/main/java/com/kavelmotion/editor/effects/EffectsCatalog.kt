package com.kavelmotion.editor.effects

data class EffectItem(
    val id: String,
    val name: String,
    val sourceStyle: String, // CapCut or Alight Motion
    val category: String
)

object EffectsCatalog {
    val capCutShakeAndFlash: List<EffectItem> = listOf(
        EffectItem("cc_sf_1", "Giật Beat Mạnh (Beat Shake)", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_2", "Chớp Trắng Nhanh (White Flash)", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_3", "Chớp Đen Nhấn Nhịp (Black Flash)", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_4", "Giật Ngang Dồn Dập (Horizontal Shake)", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_5", "Giật Dọc Nhấn Nhịp (Vertical Shake)", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_6", "Nháy Đèn Strobe 12Hz", "CapCut", "Nhịp điệu & Giật/Chớp"),
        EffectItem("cc_sf_7", "Lệch Kênh RGB Khi Giật", "CapCut", "Nhiễu & Giật/Chớp"),
        EffectItem("cc_sf_8", "Sóng Rung Sàn Nhảy (Pulse Beat)", "CapCut", "Nhịp điệu & Giật/Chớp")
    )

    val allEffects: List<EffectItem> by lazy {
        val list = mutableListOf<EffectItem>()
        list.addAll(capCutShakeAndFlash)

        val capCutGroups = listOf(
            "Video - Cơ bản" to listOf("Mờ nhẹ", "Phóng nhanh", "Nghiêng khung", "Viền sáng", "Rung nhẹ"),
            "Video - Cổ điển & Phim" to listOf("Hạt phim 8mm", "VHS Retro", "Vệt sáng phim", "TV cũ", "Độ tương phản phim"),
            "Chuyển cảnh" to listOf("Kéo vào", "Kéo ra", "Xoay camera", "Hòa tan", "Lau ngang", "Xoáy nước", "Xé khung", "Vỡ kính"),
            "Hiệu ứng Động" to listOf("Vào phóng to", "Vào trượt trái", "Ra thu nhỏ", "Ra trượt phải", "Combo nhún nhảy", "Combo lắc xoay"),
            "Văn bản" to listOf("Chữ Neon", "Chữ đổ bóng", "Chữ viền nổi", "Chữ 3D", "Chữ chạy máy", "Chữ nảy sóng"),
            "Nhãn dán & Bộ lọc" to listOf("Nhãn dán nhịp điệu", "Hòa trộn Screen", "Hòa trộn Overlay", "LUT Điện ảnh", "LUT Ấm áp", "LUT Lạnh")
        )
        capCutGroups.forEach { (cat, names) ->
            names.forEachIndexed { idx, n ->
                list.add(EffectItem("cc_${cat.hashCode()}_$idx", n, "CapCut", cat))
            }
        }

        val amCategories = listOf(
            "AM 1. Biến dạng / Bẻ cong" to listOf("Tiles (Mirror)", "Wave Warp", "Turbulent Displace", "Pinch / Bulge", "Swirl", "Squeeze", "Page Curl", "Tứ giác dọc"),
            "AM 2. Di chuyển & Biến đổi" to listOf("Oscillate", "Swing", "Pulse Size", "Random Displacement", "Auto-Shake"),
            "AM 3. Làm mờ" to listOf("Motion Blur", "Gaussian Blur", "Directional Blur", "Zoom Blur", "Lens Blur"),
            "AM 4. Màu sắc & Ánh sáng" to listOf("Exposure / Gamma", "Hue Shift", "Brightness / Contrast", "Saturation / Vibrance", "Vignette", "Colorize / Tint", "Map Range / Threshold"),
            "AM 5. Vẽ & Cạnh" to listOf("Glow", "Drop Shadow", "Glow Scan", "Drawing Progress", "Find Edges"),
            "AM 6. Mặt nạ & Khóa" to listOf("Chroma Key", "Luma Key", "Wipe", "Vignette Mask"),
            "AM 7. Lặp lại" to listOf("Linear Repeat", "Radial Repeat", "Grid Repeat"),
            "AM 8. Tạo thủ tục" to listOf("Fractal Ridges", "Fractal Cloud", "Fractal Noise", "Stripes", "Grid", "Dots", "Starfield"),
            "AM 9. 3D" to listOf("Flip Layer X", "Flip Layer Y", "Flip Layer Z", "Cube", "Sphere"),
            "AM 10. Văn bản" to listOf("Text Transform", "Text Progress", "Text Spacing"),
            "AM 11. Khác & Độ mờ" to listOf("Copy Background", "Solid Color", "Blink", "Fade In / Out")
        )
        amCategories.forEach { (cat, names) ->
            names.forEachIndexed { idx, n ->
                list.add(EffectItem("am_${cat.hashCode()}_$idx", n, "Alight Motion", cat))
            }
        }
        list
    }
}
