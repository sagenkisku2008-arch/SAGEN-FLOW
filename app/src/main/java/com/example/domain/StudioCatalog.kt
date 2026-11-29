package com.example.domain

object StudioCatalog {
    val defaultPromptSuggestions: List<PromptSuggestionItem> = listOf(
        PromptSuggestionItem(
            id = "sug_cyber_rain",
            title = "Neo-Tokyo Midnight Glide",
            prompt = "A sleek obsidian sports coupe glides through a rain-drenched neon metropolis at midnight, violet and electric blue light reflecting off wet asphalt, smooth anamorphic tracking shot",
            style = VideoStyle.CINEMATIC,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_10,
        ),
        PromptSuggestionItem(
            id = "sug_aurora_fjord",
            title = "Glacial Aurora Fjord",
            prompt = "Luminous violet and cyan aurora borealis ribbons rippling above jagged snow-dusted mountains mirrored in a still black arctic fjord, sweeping aerial camera glide",
            style = VideoStyle.NATURE,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_15,
        ),
        PromptSuggestionItem(
            id = "sug_anime_observatory",
            title = "Celestial Observatory",
            prompt = "A lone stargazer stands atop a floating celestial observatory above glowing indigo night clouds as silver meteor trails arc across a vibrant crescent moon sky",
            style = VideoStyle.ANIME,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_10,
        ),
        PromptSuggestionItem(
            id = "sug_fantasy_canyon",
            title = "Bioluminescent Crystal Falls",
            prompt = "Glowing sapphire waterfalls cascade past towering amethyst crystal monoliths inside an enchanted twilight canyon with drifting violet fireflies and soft volumetric mist",
            style = VideoStyle.FANTASY,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_15,
        ),
        PromptSuggestionItem(
            id = "sug_3d_bot",
            title = "Curious Hologram Robot",
            prompt = "A friendly matte-navy miniature robot with bright cyan visor eyes explores a futuristic inventor studio while translucent violet holographic blueprints orbit overhead",
            style = VideoStyle.CARTOON_3D,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_5,
        ),
        PromptSuggestionItem(
            id = "sug_real_espresso",
            title = "Golden Hour Espresso",
            prompt = "Slow-motion 35mm macro shot of velvety espresso pouring into a clear glass cup on dark slate, delicate steam curling upward through warm golden morning sunbeams",
            style = VideoStyle.REALISTIC,
            mode = GenerationMode.TEXT_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_5,
        ),
        PromptSuggestionItem(
            id = "sug_i2v_orbit",
            title = "Cinematic Camera Orbit",
            prompt = "Smooth 180-degree cinematic dolly orbit around the main subject with subtle atmospheric depth, gentle breeze motion, and soft neon rim highlights",
            style = VideoStyle.CINEMATIC,
            mode = GenerationMode.IMAGE_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_5,
        ),
        PromptSuggestionItem(
            id = "sug_i2v_living",
            title = "Living Scene Breeze",
            prompt = "Gentle wind rustling details naturally across the frame, drifting volumetric clouds above, subtle water and light reflections coming alive",
            style = VideoStyle.NATURE,
            mode = GenerationMode.IMAGE_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_10,
        ),
        PromptSuggestionItem(
            id = "sug_i2v_anime_aura",
            title = "Anime Energy Awakening",
            prompt = "Glowing violet and electric cyan energy wisps rising gracefully around the subject with subtle hair and fabric wind motion and dramatic anime lighting",
            style = VideoStyle.ANIME,
            mode = GenerationMode.IMAGE_TO_VIDEO,
            recommendedDuration = VideoDuration.SEC_5,
        ),
    )
}
