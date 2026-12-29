package com.arvan.storystudio

data class StoryPreset(
    val title: String,
    val width: Int,
    val height: Int
) {
    companion object {
        val presets = listOf(
            StoryPreset("استوری", 1080, 1920),
            StoryPreset("پست عمودی", 1080, 1350),
            StoryPreset("مربع", 1080, 1080)
        )
    }
}
