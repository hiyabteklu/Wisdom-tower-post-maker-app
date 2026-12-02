package com.wisdomtower.post

/**
 * Family 1 — Letter & Number (6 templates: ltr-portal, ltr-coverline, ltr-number, ltr-alphabet, ltr-bigword, ltr-mirrorsplit).
 * Built for 4:3, 9:16, and 16:9 using PostSize.pick3. No waves, rings, dot grids, stripes, or gems.
 */
internal val LetterTemplates: List<PostTemplateSpec> = listOf(
    // 1. ltr-portal — Suspended Mobiles (Batch 1 replacement)
    PostTemplateSpec(
        id = "ltr-portal",
        name = "Suspended Mobiles",
        family = "Letter",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "FOCUS",
            PostSlots.EYEBROW to "WISDOM TOWER · 2026",
            PostSlots.HEADLINE to "SUSPENDED IN CLARITY.",
            PostSlots.BODY to "Insert a transparent cutout below or let the hanging orbs carry your headline."
        ),
        looks = listOf(
            TemplateLook("Obsidian cyan", "#22D3EE", "#050914", PostBase.DARK),
            TemplateLook("Gallery ivory", "#D97706", "#FAF6EE", PostBase.LIGHT),
            TemplateLook("Violet dusk", "#A855F7", "#090614", PostBase.DARK),
            TemplateLook("Emerald studio", "#10B981", "#05110D", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                safeFit = false,
                decor = listOf(
                    DecorBox(DecorShape.SUSPENDED_MOBILES, 0.04f, 0.08f, 0.92f, 0.42f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.08f, w = 0.92f, h = 0.42f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.14f, y = 0.68f, w = 0.72f, h = 0.036f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.20f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.725f, w = 0.84f, h = 0.095f,
                        size = 66f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 55, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.12f, y = 0.825f, w = 0.76f, h = 0.055f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.SUSPENDED_MOBILES, 0.04f, 0.07f, 0.92f, 0.48f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.07f, w = 0.92f, h = 0.48f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.18f, y = 0.65f, w = 0.64f, h = 0.042f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.705f, w = 0.84f, h = 0.105f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.14f, y = 0.82f, w = 0.72f, h = 0.06f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.SUSPENDED_MOBILES, 0.05f, 0.06f, 0.90f, 0.50f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.05f, y = 0.06f, w = 0.90f, h = 0.50f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.22f, y = 0.62f, w = 0.56f, h = 0.048f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.68f, w = 0.80f, h = 0.12f,
                        size = 66f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.18f, y = 0.81f, w = 0.64f, h = 0.065f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            )
        )
    },

    // 2. ltr-coverline — 45° Layered Mobile Mockup (replaces old Cover Line with 1..4 3D layered mobile screens)
    PostTemplateSpec(
        id = "ltr-coverline",
        name = "Cover Line",
        family = "Letter",
        slots = emptyList(),
        sample = emptyMap(),
        looks = listOf(
            TemplateLook("Cobalt studio", "#38BDF8", "#071E3D", PostBase.DARK),
            TemplateLook("Vogue gold", "#F59E0B", "#070910", PostBase.DARK),
            TemplateLook("Emerald folio", "#10B981", "#05110D", PostBase.DARK),
            TemplateLook("Light showcase", "#2563EB", "#F8FAFC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.DEVICE_3D,
                        x = 0.05f,
                        y = 0.135f,
                        w = 0.90f,
                        h = 0.65f,
                        tone = PostTone.ACCENT,
                        secondaryTone = PostTone.DEEP,
                        variant = 4
                    )
                ),
                slots = emptyList(),
                bare = true,
                safeFit = true
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.DEVICE_3D,
                        x = 0.06f,
                        y = 0.045f,
                        w = 0.88f,
                        h = 0.91f,
                        tone = PostTone.ACCENT,
                        secondaryTone = PostTone.DEEP,
                        variant = 4
                    )
                ),
                slots = emptyList(),
                bare = true,
                safeFit = true
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.DEVICE_3D,
                        x = 0.12f,
                        y = 0.04f,
                        w = 0.76f,
                        h = 0.92f,
                        tone = PostTone.ACCENT,
                        secondaryTone = PostTone.DEEP,
                        variant = 4
                    )
                ),
                slots = emptyList(),
                bare = true,
                safeFit = true
            )
        )
    },

    // 3. ltr-number — Knockout Portrait Type (Batch 1 Idea 1: Giant photo-filled letters + Cutout bursting out)
    PostTemplateSpec(
        id = "ltr-number",
        name = "Knockout Portrait Type",
        family = "Letter",
        slots = listOf(PostSlots.NUMBER, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.NUMBER to "01",
            PostSlots.EYEBROW to "KNOCKOUT EDITION · CHAPTER 01",
            PostSlots.HEADLINE to "Break out of the frame. Own your rank.",
            PostSlots.BODY to "Your photo fills the monumental 3D letterforms while your cutout bursts out above the top edge."
        ),
        looks = listOf(
            TemplateLook("Gold knockout", "#F59E0B", "#060911", PostBase.DARK),
            TemplateLook("Emerald knockout", "#10B981", "#040F0B", PostBase.DARK),
            TemplateLook("Crimson studio", "#F43F5E", "#10060B", PostBase.DARK),
            TemplateLook("Gallery daylight", "#2563EB", "#F8FAFC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.24f, 0.08f, 0.52f, 0.50f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.04f, 0.14f, 0.92f, 0.48f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.04f, 0.14f, 0.92f, 0.48f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.65f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.65f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.04f, y = 0.14f, w = 0.92f, h = 0.48f,
                        size = 480f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.675f, w = 0.54f, h = 0.038f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.725f, w = 0.80f, h = 0.085f,
                        size = 48f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.815f, w = 0.80f, h = 0.052f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.24f, 0.06f, 0.52f, 0.52f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.04f, 0.12f, 0.92f, 0.50f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.04f, 0.12f, 0.92f, 0.50f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.65f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.65f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.04f, y = 0.12f, w = 0.92f, h = 0.50f,
                        size = 460f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.675f, w = 0.46f, h = 0.042f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.725f, w = 0.80f, h = 0.085f,
                        size = 46f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.815f, w = 0.80f, h = 0.052f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.11f, 0.08f, 0.36f, 0.72f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.03f, 0.12f, 0.50f, 0.76f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.KNOCKOUT_PORTRAIT_TYPE, 0.03f, 0.12f, 0.50f, 0.76f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.56f, 0.16f, 0.39f, 0.68f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.56f, 0.16f, 0.39f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.03f, y = 0.12f, w = 0.50f, h = 0.76f,
                        size = 440f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.59f, y = 0.21f, w = 0.33f, h = 0.052f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.59f, y = 0.29f, w = 0.33f, h = 0.32f,
                        size = 48f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.59f, y = 0.64f, w = 0.33f, h = 0.16f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            )
        )
    },

    // 4. ltr-alphabet — Typographic Floor Shadow (Batch 1 Idea 2: Cutout's cast shadow on the floor is made of 3D perspective words)
    PostTemplateSpec(
        id = "ltr-alphabet",
        name = "Typographic Floor Shadow",
        family = "Letter",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "UNSTOPPABLE",
            PostSlots.EYEBROW to "STUDIO FLOOR PERSPECTIVE",
            PostSlots.HEADLINE to "Your shadow speaks louder than doubt.",
            PostSlots.BODY to "Stand on the horizon line while your cast floor shadow stretches forward in 3D perspective words."
        ),
        looks = listOf(
            TemplateLook("Gold spotlight", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Emerald stage", "#10B981", "#040F0C", PostBase.DARK),
            TemplateLook("Cobalt beam", "#38BDF8", "#050A14", PostBase.DARK),
            TemplateLook("Crimson theater", "#F43F5E", "#11060A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.28f, 0.13f, 0.44f, 0.41f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.TYPOGRAPHIC_FLOOR_SHADOW, 0.0f, 0.0f, 1.0f, 0.92f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.08f, y = 0.55f, w = 0.84f, h = 0.24f,
                        size = 180f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.72f, w = 0.84f, h = 0.12f,
                        size = 48f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.08f, y = 0.07f, w = 0.56f, h = 0.038f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.08f, y = 0.845f, w = 0.84f, h = 0.055f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.28f, 0.11f, 0.44f, 0.42f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.TYPOGRAPHIC_FLOOR_SHADOW, 0.0f, 0.0f, 1.0f, 0.92f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.08f, y = 0.54f, w = 0.84f, h = 0.24f,
                        size = 170f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.72f, w = 0.84f, h = 0.12f,
                        size = 46f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.07f, y = 0.07f, w = 0.48f, h = 0.042f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.84f, w = 0.80f, h = 0.055f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.32f, 0.09f, 0.36f, 0.43f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.TYPOGRAPHIC_FLOOR_SHADOW, 0.0f, 0.0f, 1.0f, 0.92f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.10f, y = 0.53f, w = 0.80f, h = 0.24f,
                        size = 165f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.72f, w = 0.80f, h = 0.12f,
                        size = 44f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.06f, y = 0.08f, w = 0.36f, h = 0.048f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.14f, y = 0.84f, w = 0.72f, h = 0.055f,
                        size = 21f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            )
        )
    },

    // 5. ltr-bigword — Big word
    PostTemplateSpec(
        id = "ltr-bigword",
        name = "Big word",
        family = "Letter",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "FOCUS",
            PostSlots.EYEBROW to "DAILY DISCIPLINE",
            PostSlots.HEADLINE to "Guard your morning hours before the world asks for them.",
            PostSlots.BODY to "One uninterrupted hour builds more momentum than a fragmented day."
        ),
        looks = listOf(
            TemplateLook("Gold punch", "#F59E0B", "#080B12", PostBase.DARK),
            TemplateLook("Electric cyan", "#06B6D4", "#050B14", PostBase.DARK),
            TemplateLook("Editorial red", "#E11D48", "#FAF8F5", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.LINE, 0.15f, 0.17f, 0.70f, 0.002f, PostTone.MUTED, alpha = 90, panel = true),
                    DecorBox(DecorShape.BAR, 0.04f, 0.36f, 0.92f, 0.22f, PostTone.ACCENT, alpha = 235, panel = true, rotate = -4f)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.15f, y = 0.12f, w = 0.70f, h = 0.04f,
                        size = 22f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.22f, w = 0.92f, h = 0.46f,
                        size = 340f, font = PostFont.CONDENSED, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 70, mode = ShadowMode.HARD)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.70f, w = 0.84f, h = 0.10f,
                        size = 42f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.06f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.81f, w = 0.80f, h = 0.08f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.LINE, 0.20f, 0.17f, 0.60f, 0.002f, PostTone.MUTED, alpha = 90, panel = true),
                    DecorBox(DecorShape.BAR, 0.04f, 0.35f, 0.92f, 0.25f, PostTone.ACCENT, alpha = 235, panel = true, rotate = -4f)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.20f, y = 0.11f, w = 0.60f, h = 0.045f,
                        size = 21f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.20f, w = 0.92f, h = 0.50f,
                        size = 340f, font = PostFont.CONDENSED, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 70, mode = ShadowMode.HARD)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.72f, w = 0.84f, h = 0.10f,
                        size = 40f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.06f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.83f, w = 0.80f, h = 0.07f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.BAR, 0.04f, 0.33f, 0.92f, 0.28f, PostTone.ACCENT, alpha = 235, panel = true, rotate = -3f)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.25f, y = 0.11f, w = 0.50f, h = 0.05f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.18f, w = 0.92f, h = 0.52f,
                        size = 360f, font = PostFont.CONDENSED, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 70, mode = ShadowMode.HARD)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.12f, y = 0.72f, w = 0.76f, h = 0.09f,
                        size = 38f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.16f, y = 0.82f, w = 0.68f, h = 0.07f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            )
        )
    },

    // 6. ltr-mirrorsplit — Split-Reality X-Ray Loupe ("Before & After Optical Lens")
    PostTemplateSpec(
        id = "ltr-mirrorsplit",
        name = "Split-Reality X-Ray Loupe",
        family = "Letter",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "STUDY TRANSFORMATION · X-RAY LOUPE",
            PostSlots.HEADLINE to "FROM TRICKY QUESTION TO STEP-BY-STEP SOLUTION.",
            PostSlots.BODY to "The tilted optical glass loupe magnifies your solved key detail in razor-sharp full color."
        ),
        looks = listOf(
            TemplateLook("Gold razor", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Mint razor", "#10B981", "#05100C", PostBase.DARK),
            TemplateLook("Crimson razor", "#F43F5E", "#12060A", PostBase.DARK),
            TemplateLook("Cobalt paper", "#2563EB", "#F8FAFC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.SPLIT_XRAY_LOUPE, 0.05f, 0.08f, 0.90f, 0.54f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.645f, 0.88f, 0.235f, PostTone.DEEP, alpha = 242, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.645f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.67f, w = 0.80f, h = 0.038f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.715f, w = 0.80f, h = 0.092f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.815f, w = 0.80f, h = 0.055f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.SPLIT_XRAY_LOUPE, 0.04f, 0.09f, 0.51f, 0.78f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.57f, 0.16f, 0.38f, 0.66f, PostTone.DEEP, alpha = 242, panel = true),
                    DecorBox(DecorShape.BAR, 0.57f, 0.16f, 0.38f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.60f, y = 0.21f, w = 0.32f, h = 0.048f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.60f, y = 0.29f, w = 0.32f, h = 0.31f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.60f, y = 0.63f, w = 0.32f, h = 0.16f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.SPLIT_XRAY_LOUPE, 0.04f, 0.08f, 0.49f, 0.80f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.68f, PostTone.DEEP, alpha = 242, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.20f, w = 0.34f, h = 0.052f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.28f, w = 0.34f, h = 0.32f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.63f, w = 0.34f, h = 0.16f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            )
        )
    }
)
