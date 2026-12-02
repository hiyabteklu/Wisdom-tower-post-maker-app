package com.wisdomtower.post

/**
 * Family 5 — Marketing & Announcements (6 templates: 5 new designs: mkt-poster, mkt-ticket,
 * mkt-download, mkt-notice, mkt-milestone + 1 kept design: mkt-follow).
 * Built for 4:3, 9:16, and 16:9 using PostSize.pick3.
 */
internal val MarketingTemplates: List<PostTemplateSpec> = listOf(
    // 1. mkt-poster — Wet Obsidian Mirror Stage (Batch 2 replacement: glossy studio floor auto-reflecting cutout PNG)
    PostTemplateSpec(
        id = "mkt-poster",
        name = "Wet Obsidian Mirror",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "NEW SEASON LAUNCH · 2026 COHORT",
            PostSlots.HEADLINE to "Built for top scholars.",
            PostSlots.BODY to "Insert any BG-removed person, book, or device — the wet studio mirror floor reflects it automatically.",
            PostSlots.BUTTON to "EXPLORE NOW"
        ),
        looks = listOf(
            TemplateLook("Obsidian gold", "#F59E0B", "#05070D", PostBase.DARK),
            TemplateLook("Emerald mirror", "#10B981", "#040D0B", PostBase.DARK),
            TemplateLook("Cobalt keynote", "#38BDF8", "#050B18", PostBase.DARK),
            TemplateLook("Marble studio", "#2563EB", "#F5F7FC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                cutout = CutoutBox(0.18f, 0.22f, 0.64f, 0.40f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.OBSIDIAN_MIRROR_STAGE,
                        x = 0.0f, y = 0.62f, w = 1.0f, h = 0.38f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP,
                        layer = DecorLayer.BEHIND_PHOTO, panel = true
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.12f, 0.13f, 0.76f, 0.036f, 20f, PostFont.BOLD, PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.66f, 0.84f, 0.080f, 52f, PostFont.DISPLAY, PostTone.TEXT, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.12f, 0.748f, 0.76f, 0.048f, 22f, PostFont.REGULAR, PostTone.MUTED, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.26f, 0.808f, 0.48f, 0.050f, 21f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                cutout = CutoutBox(0.24f, 0.15f, 0.52f, 0.49f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.OBSIDIAN_MIRROR_STAGE,
                        x = 0.0f, y = 0.64f, w = 1.0f, h = 0.36f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP,
                        layer = DecorLayer.BEHIND_PHOTO, panel = true
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.12f, 0.06f, 0.76f, 0.040f, 20f, PostFont.BOLD, PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.68f, 0.84f, 0.105f, 54f, PostFont.DISPLAY, PostTone.TEXT, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.14f, 0.79f, 0.72f, 0.052f, 22f, PostFont.REGULAR, PostTone.MUTED, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.32f, 0.858f, 0.36f, 0.056f, 21f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                cutout = CutoutBox(0.50f, 0.10f, 0.42f, 0.58f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.OBSIDIAN_MIRROR_STAGE,
                        x = 0.0f, y = 0.68f, w = 1.0f, h = 0.32f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP,
                        layer = DecorLayer.BEHIND_PHOTO, panel = true
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.06f, 0.16f, 0.40f, 0.048f, 20f, PostFont.BOLD, PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.06f, 0.24f, 0.42f, 0.30f, 58f, PostFont.DISPLAY, PostTone.TEXT, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.06f, 0.56f, 0.40f, 0.14f, 23f, PostFont.REGULAR, PostTone.MUTED, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.06f, 0.74f, 0.28f, 0.082f, 21f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            )
        )
    },

    // 2. mkt-ticket — Holographic Backstage VIP Pass ("Translucent Acrylic Lanyard" — 2 photo slots)
    PostTemplateSpec(
        id = "mkt-ticket",
        name = "Holographic VIP Pass",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "ALL-ACCESS BACKSTAGE CREDENTIAL",
            PostSlots.HEADLINE to "National Exam Strategy Masterclass",
            PostSlots.BODY to "Sunday · 2:00 PM EAT · Holographic Scholar Pass",
            PostSlots.BUTTON to "CLAIM VIP PASS →"
        ),
        looks = listOf(
            TemplateLook("Hologram gold", "#F59E0B", "#060B16", PostBase.DARK),
            TemplateLook("Iridescent mint", "#10B981", "#040E0B", PostBase.DARK),
            TemplateLook("Prism cyan", "#38BDF8", "#061120", PostBase.DARK),
            TemplateLook("Gallery frost", "#2563EB", "#F4F7FB", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.HOLOGRAPHIC_VIP_PASS,
                        x = 0.05f, y = 0.14f, w = 0.90f, h = 0.50f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.12f, 0.09f, 0.76f, 0.038f, 28f, PostFont.BOLD, PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.655f, 0.84f, 0.085f, 64f, PostFont.DISPLAY, PostTone.TEXT, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.12f, 0.748f, 0.76f, 0.044f, 34f, PostFont.REGULAR, PostTone.MUTED, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.24f, 0.805f, 0.52f, 0.054f, 28f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.HOLOGRAPHIC_VIP_PASS,
                        x = 0.06f, y = 0.10f, w = 0.88f, h = 0.57f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.14f, 0.045f, 0.72f, 0.042f, 28f, PostFont.BOLD, PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.695f, 0.84f, 0.10f, 64f, PostFont.DISPLAY, PostTone.TEXT, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.12f, 0.805f, 0.76f, 0.048f, 34f, PostFont.REGULAR, PostTone.MUTED, centered = true, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.28f, 0.865f, 0.44f, 0.06f, 28f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.HOLOGRAPHIC_VIP_PASS,
                        x = 0.42f, y = 0.05f, w = 0.54f, h = 0.88f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.06f, 0.16f, 0.34f, 0.05f, 28f, PostFont.BOLD, PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.06f, 0.24f, 0.34f, 0.32f, 68f, PostFont.DISPLAY, PostTone.TEXT, fit = FitMode.FILL),
                    SlotBox(PostSlots.BODY, 0.06f, 0.59f, 0.34f, 0.14f, 34f, PostFont.REGULAR, PostTone.MUTED, fit = FitMode.FILL),
                    SlotBox(PostSlots.BUTTON, 0.06f, 0.76f, 0.28f, 0.08f, 28f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            )
        )
    },

    // 3. mkt-docstack (42/70) — Idea 12: 3D Crosswalk Stripes Where Each Stripe Is a Giant Word ("Asphalt Perspective")
    PostTemplateSpec(
        id = "mkt-docstack",
        name = "Asphalt Word Crosswalk",
        family = "Marketing",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.WORD to "MOMENTUM",
            PostSlots.EYEBROW to "3D PERSPECTIVE CROSSWALK · ጉዞ",
            PostSlots.HEADLINE to "OWN EVERY STEP FORWARD.",
            PostSlots.BUTTON to "START THE JOURNEY →"
        ),
        looks = listOf(
            TemplateLook("Highway amber", "#F59E0B", "#060911", PostBase.DARK),
            TemplateLook("Emerald avenue", "#10B981", "#050E0B", PostBase.DARK),
            TemplateLook("Neon cobalt", "#38BDF8", "#050A15", PostBase.DARK),
            TemplateLook("Crimson runway", "#F43F5E", "#10060A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.24f, 0.14f, 0.52f, 0.44f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ASPHALT_PERSPECTIVE_CROSSWALK, 0.04f, 0.09f, 0.92f, 0.56f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.67f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.67f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.24f, w = 0.88f, h = 0.38f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.10f, 0.692f, 0.80f, 0.036f, size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.10f, 0.734f, 0.80f, 0.080f, size = 58f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
                    SlotBox(PostSlots.BUTTON, 0.22f, 0.822f, 0.56f, 0.052f, size = 26f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.24f, 0.12f, 0.52f, 0.46f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ASPHALT_PERSPECTIVE_CROSSWALK, 0.05f, 0.08f, 0.90f, 0.56f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.22f, w = 0.88f, h = 0.40f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.10f, 0.682f, 0.80f, 0.036f, size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.10f, 0.724f, 0.80f, 0.080f, size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
                    SlotBox(PostSlots.BUTTON, 0.24f, 0.814f, 0.52f, 0.054f, size = 26f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.12f, 0.14f, 0.32f, 0.68f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ASPHALT_PERSPECTIVE_CROSSWALK, 0.04f, 0.09f, 0.48f, 0.80f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.70f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.26f, w = 0.48f, h = 0.58f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.58f, 0.22f, 0.34f, 0.048f, size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.58f, 0.30f, 0.34f, 0.30f, size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.94f),
                    SlotBox(PostSlots.BUTTON, 0.58f, 0.66f, 0.32f, 0.080f, size = 26f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            )
        )
    },

    // 4. mkt-alerttape — Alert Tape (replaces mkt-notice)
    PostTemplateSpec(
        id = "mkt-alerttape",
        name = "Alert Tape",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "URGENT ALERT",
            PostSlots.HEADLINE to "BREAKING",
            PostSlots.BUTTON to "SATURDAY · 9:00 AM"
        ),
        looks = listOf(
            TemplateLook("Amber alert", "#F59E0B", "#080A10", PostBase.DARK),
            TemplateLook("Crimson alert", "#EF4444", "#0D0608", PostBase.DARK),
            TemplateLook("Official paper", "#DC2626", "#FAF7F2", PostBase.LIGHT),
            TemplateLook("Cyber lime", "#10B981", "#05100C", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.DIAG,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.TAPE_BAND, 0.0f, 0.14f, 1.0f, 0.72f, PostTone.ACCENT, secondaryTone = PostTone.DARK),
                    DecorBox(DecorShape.CARD, 0.08f, 0.34f, 0.84f, 0.30f, PostTone.DEEP, alpha = 245, panel = true),
                    DecorBox(DecorShape.FRAME, 0.08f, 0.34f, 0.84f, 0.30f, PostTone.ACCENT, alpha = 230)
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.24f, 0.10f, 0.52f, 0.045f, size = 21f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.HEADLINE, 0.12f, 0.37f, 0.76f, 0.24f, size = 160f, font = PostFont.CONDENSED, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.GLITCH_SPLIT),
                    SlotBox(PostSlots.BUTTON, 0.22f, 0.78f, 0.56f, 0.062f, size = 24f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.DIAG,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.TAPE_BAND, 0.0f, 0.14f, 1.0f, 0.72f, PostTone.ACCENT, secondaryTone = PostTone.DARK),
                    DecorBox(DecorShape.CARD, 0.10f, 0.30f, 0.80f, 0.36f, PostTone.DEEP, alpha = 245, panel = true),
                    DecorBox(DecorShape.FRAME, 0.10f, 0.30f, 0.80f, 0.36f, PostTone.ACCENT, alpha = 230)
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.26f, 0.09f, 0.48f, 0.048f, size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.HEADLINE, 0.14f, 0.33f, 0.72f, 0.30f, size = 160f, font = PostFont.CONDENSED, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.GLITCH_SPLIT),
                    SlotBox(PostSlots.BUTTON, 0.28f, 0.78f, 0.44f, 0.072f, size = 23f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.DIAG,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.TAPE_BAND, 0.0f, 0.12f, 1.0f, 0.76f, PostTone.ACCENT, secondaryTone = PostTone.DARK),
                    DecorBox(DecorShape.CARD, 0.14f, 0.28f, 0.72f, 0.40f, PostTone.DEEP, alpha = 245, panel = true),
                    DecorBox(DecorShape.FRAME, 0.14f, 0.28f, 0.72f, 0.40f, PostTone.ACCENT, alpha = 230)
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.30f, 0.08f, 0.40f, 0.052f, size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.HEADLINE, 0.18f, 0.32f, 0.64f, 0.32f, size = 160f, font = PostFont.CONDENSED, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.GLITCH_SPLIT),
                    SlotBox(PostSlots.BUTTON, 0.34f, 0.78f, 0.32f, 0.08f, size = 23f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            )
        )
    },

    // 5. mkt-monument — Number Monument (replaces mkt-milestone)
    PostTemplateSpec(
        id = "mkt-monument",
        name = "Number Monument",
        family = "Marketing",
        slots = listOf(PostSlots.NUMBER, PostSlots.EYEBROW, PostSlots.HEADLINE),
        sample = mapOf(
            PostSlots.NUMBER to "50K",
            PostSlots.EYEBROW to "MILESTONE UNLOCKED",
            PostSlots.HEADLINE to "THANK YOU"
        ),
        looks = listOf(
            TemplateLook("Celebration gold", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Emerald milestone", "#10B981", "#05100C", PostBase.DARK),
            TemplateLook("Royal violet", "#8B5CF6", "#0A0714", PostBase.DARK),
            TemplateLook("Ivory gold", "#D97706", "#FAF6EE", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.STARBURST, 0.08f, 0.12f, 0.84f, 0.56f, PostTone.ACCENT, alpha = 150),
                    DecorBox(DecorShape.MONUMENT_SLAB, 0.12f, 0.18f, 0.76f, 0.44f, PostTone.ACCENT, secondaryTone = PostTone.DEEP, alpha = 240)
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.20f, 0.09f, 0.60f, 0.045f, size = 21f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.NUMBER, 0.14f, 0.20f, 0.72f, 0.40f, size = 320f, font = PostFont.CONDENSED, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.EXTRUDE, fxTo = PostTone.DARK),
                    SlotBox(PostSlots.HEADLINE, 0.10f, 0.66f, 0.80f, 0.16f, size = 120f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, shadow = TextShadow(strength = 75, mode = ShadowMode.GLOW))
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.STARBURST, 0.08f, 0.12f, 0.84f, 0.58f, PostTone.ACCENT, alpha = 150),
                    DecorBox(DecorShape.MONUMENT_SLAB, 0.14f, 0.18f, 0.72f, 0.46f, PostTone.ACCENT, secondaryTone = PostTone.DEEP, alpha = 240)
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.22f, 0.09f, 0.56f, 0.048f, size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.NUMBER, 0.16f, 0.20f, 0.68f, 0.42f, size = 320f, font = PostFont.CONDENSED, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.EXTRUDE, fxTo = PostTone.DARK),
                    SlotBox(PostSlots.HEADLINE, 0.12f, 0.67f, 0.76f, 0.16f, size = 110f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, shadow = TextShadow(strength = 75, mode = ShadowMode.GLOW))
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(DecorShape.STARBURST, 0.06f, 0.10f, 0.46f, 0.80f, PostTone.ACCENT, alpha = 150),
                    DecorBox(DecorShape.MONUMENT_SLAB, 0.08f, 0.14f, 0.42f, 0.72f, PostTone.ACCENT, secondaryTone = PostTone.DEEP, alpha = 240)
                ),
                slots = listOf(
                    SlotBox(PostSlots.NUMBER, 0.10f, 0.18f, 0.38f, 0.64f, size = 320f, font = PostFont.CONDENSED, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, fx = TextFx.EXTRUDE, fxTo = PostTone.DARK),
                    SlotBox(PostSlots.EYEBROW, 0.54f, 0.24f, 0.38f, 0.055f, size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f),
                    SlotBox(PostSlots.HEADLINE, 0.54f, 0.34f, 0.40f, 0.34f, size = 110f, font = PostFont.DISPLAY, tone = PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER)
                )
            )
        )
    },

    // 6. mkt-follow — Spatial Glass Orbit ("3D Ecosystem Hub")
    PostTemplateSpec(
        id = "mkt-follow",
        name = "Spatial Glass Orbit",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "STAY CONNECTED",
            PostSlots.HEADLINE to "Follow Wisdom Tower on every channel",
            PostSlots.BODY to "Daily study cards, live Q&A streams, and full chapter notes.",
            PostSlots.BUTTON to "TAP LINKS BELOW"
        ),
        looks = listOf(
            TemplateLook("Social gold", "#F59E0B", "#070910", PostBase.DARK),
            TemplateLook("Social mint", "#10B981", "#05100C", PostBase.DARK),
            TemplateLook("Social light", "#2563EB", "#F4F7FB", PostBase.LIGHT),
            TemplateLook("Cosmic violet", "#A855F7", "#080614", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.SPATIAL_GLASS_ORBIT, 0.04f, 0.41f, 0.92f, 0.37f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.18f, y = 0.115f, w = 0.64f, h = 0.042f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.17f, w = 0.84f, h = 0.14f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.32f, w = 0.80f, h = 0.075f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.22f, y = 0.81f, w = 0.56f, h = 0.06f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.SPATIAL_GLASS_ORBIT, 0.05f, 0.40f, 0.90f, 0.39f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.20f, y = 0.095f, w = 0.60f, h = 0.044f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.155f, w = 0.84f, h = 0.145f,
                        size = 62f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.12f, y = 0.31f, w = 0.76f, h = 0.075f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.28f, y = 0.82f, w = 0.44f, h = 0.068f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.SPATIAL_GLASS_ORBIT, 0.46f, 0.10f, 0.50f, 0.80f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.06f, y = 0.18f, w = 0.36f, h = 0.05f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.06f, y = 0.26f, w = 0.38f, h = 0.26f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.06f, y = 0.55f, w = 0.38f, h = 0.13f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.06f, y = 0.72f, w = 0.32f, h = 0.08f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            )
        )
    },

    // 7. mkt-countdown — Split-Flap Airport Solari Board ("Mechanical Departure Flip-Counter")
    PostTemplateSpec(
        id = "mkt-countdown",
        name = "Solari Split-Flap Board",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.NUMBER, PostSlots.WORD, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "FINAL REGISTRATION WINDOW",
            PostSlots.NUMBER to "03",
            PostSlots.WORD to "DAYS LEFT",
            PostSlots.HEADLINE to "National Exam Prep Cohort Closes Soon",
            PostSlots.BODY to "Secure your study pack, mock exams, and live tutoring seat before midnight.",
            PostSlots.BUTTON to "REGISTER NOW →"
        ),
        looks = listOf(
            TemplateLook("Solari amber", "#F59E0B", "#070A11", PostBase.DARK),
            TemplateLook("Terminal crimson", "#EF4444", "#0B0709", PostBase.DARK),
            TemplateLook("Swiss station light", "#DC2626", "#F5F5F0", PostBase.LIGHT),
            TemplateLook("Departure emerald", "#10B981", "#050E0B", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                decor = listOf(
                    DecorBox(DecorShape.SOLARI_SPLIT_FLAP_BOARD, 0.10f, 0.14f, 0.80f, 0.32f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.12f, y = 0.085f, w = 0.76f, h = 0.04f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.16f, y = 0.175f, w = 0.68f, h = 0.19f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.ACCENT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.30f, y = 0.397f, w = 0.40f, h = 0.038f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.49f, w = 0.84f, h = 0.16f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.67f, w = 0.80f, h = 0.09f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.18f, y = 0.79f, w = 0.64f, h = 0.068f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                decor = listOf(
                    DecorBox(DecorShape.SOLARI_SPLIT_FLAP_BOARD, 0.04f, 0.18f, 0.40f, 0.56f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.07f, y = 0.25f, w = 0.34f, h = 0.33f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.ACCENT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.13f, y = 0.628f, w = 0.22f, h = 0.052f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.47f, y = 0.18f, w = 0.47f, h = 0.045f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.47f, y = 0.25f, w = 0.47f, h = 0.26f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.47f, y = 0.53f, w = 0.47f, h = 0.12f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.47f, y = 0.68f, w = 0.39f, h = 0.075f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.RAYS,
                decor = listOf(
                    DecorBox(DecorShape.SOLARI_SPLIT_FLAP_BOARD, 0.04f, 0.16f, 0.38f, 0.64f, PostTone.ACCENT, secondaryTone = PostTone.DEEP)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.NUMBER,
                        x = 0.07f, y = 0.24f, w = 0.32f, h = 0.38f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.ACCENT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.13f, y = 0.672f, w = 0.20f, h = 0.058f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.45f, y = 0.18f, w = 0.49f, h = 0.05f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.45f, y = 0.26f, w = 0.49f, h = 0.28f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.45f, y = 0.56f, w = 0.49f, h = 0.12f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.45f, y = 0.71f, w = 0.36f, h = 0.085f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT
                    )
                )
            )
        )
    },

    // 8. mkt-seal (47/70) — Idea 13: Acoustic Shockwave Rings Made of Curved Words ("Sonic Boom Cutout")
    PostTemplateSpec(
        id = "mkt-seal",
        name = "Sonic Boom Shockwave",
        family = "Marketing",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.WORD to "RESONANCE",
            PostSlots.EYEBROW to "ACOUSTIC SHOCKWAVE · ሞገድ",
            PostSlots.HEADLINE to "MAKE YOUR IMPACT FELT.",
            PostSlots.BODY to "Three concentric shockwave rings refract your photo and orbit 360° curved typography around your cutout subject.",
            PostSlots.BUTTON to "FEEL THE WAVE"
        ),
        looks = listOf(
            TemplateLook("Sonic gold", "#F59E0B", "#060912", PostBase.DARK),
            TemplateLook("Shockwave cyan", "#38BDF8", "#050A16", PostBase.DARK),
            TemplateLook("Pulse emerald", "#10B981", "#040F0B", PostBase.DARK),
            TemplateLook("Mach crimson", "#F43F5E", "#100509", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.24f, 0.17f, 0.52f, 0.45f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.SONIC_BOOM_SHOCKWAVE, 0.05f, 0.09f, 0.90f, 0.55f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.12f, w = 0.88f, h = 0.48f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.10f, 0.682f, 0.80f, 0.034f, 24f, PostFont.BOLD, PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.10f, 0.722f, 0.80f, 0.084f, 56f, PostFont.DISPLAY, PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
                    SlotBox(PostSlots.BODY, 0.10f, 0.812f, 0.56f, 0.060f, 28f, PostFont.REGULAR, PostTone.MUTED, fit = FitMode.FILL, anchor = VAnchor.TOP),
                    SlotBox(PostSlots.BUTTON, 0.68f, 0.820f, 0.22f, 0.048f, 22f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.24f, 0.14f, 0.52f, 0.48f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.SONIC_BOOM_SHOCKWAVE, 0.05f, 0.08f, 0.90f, 0.56f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.10f, w = 0.88f, h = 0.50f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.10f, 0.680f, 0.80f, 0.036f, 24f, PostFont.BOLD, PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.10f, 0.722f, 0.80f, 0.084f, 56f, PostFont.DISPLAY, PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
                    SlotBox(PostSlots.BODY, 0.10f, 0.812f, 0.56f, 0.058f, 28f, PostFont.REGULAR, PostTone.MUTED, fit = FitMode.FILL, anchor = VAnchor.TOP),
                    SlotBox(PostSlots.BUTTON, 0.68f, 0.818f, 0.22f, 0.050f, 22f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.12f, 0.16f, 0.32f, 0.68f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.SONIC_BOOM_SHOCKWAVE, 0.04f, 0.09f, 0.48f, 0.80f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.70f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.09f, w = 0.48f, h = 0.80f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(PostSlots.EYEBROW, 0.58f, 0.20f, 0.34f, 0.048f, 24f, PostFont.BOLD, PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1),
                    SlotBox(PostSlots.HEADLINE, 0.58f, 0.28f, 0.34f, 0.28f, 62f, PostFont.DISPLAY, PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
                    SlotBox(PostSlots.BODY, 0.58f, 0.58f, 0.34f, 0.14f, 28f, PostFont.REGULAR, PostTone.MUTED, fit = FitMode.FILL, anchor = VAnchor.TOP),
                    SlotBox(PostSlots.BUTTON, 0.58f, 0.74f, 0.26f, 0.070f, 22f, PostFont.BOLD, PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1)
                )
            )
        )
    },

    // 9. mkt-floating-hero — 3D Collector's Slipcase & Foil Cards ("Collector's Box Monolith" — 3 photo slots)
    PostTemplateSpec(
        id = "mkt-floating-hero",
        name = "3D Collector's Slipcase",
        family = "Marketing",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "COLLECTOR'S ARCHIVE EDITION",
            PostSlots.HEADLINE to "ALL-IN-ONE STUDY KIT",
            PostSlots.BUTTON to "UNLOCK BOX SET →"
        ),
        looks = listOf(
            TemplateLook("Gold foil edition", "#F59E0B", "#071020", PostBase.DARK),
            TemplateLook("Emerald slipcase", "#10B981", "#05120E", PostBase.DARK),
            TemplateLook("Cobalt monolith", "#38BDF8", "#071528", PostBase.DARK),
            TemplateLook("Gallery linen light", "#2563EB", "#F5F7FC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.COLLECTOR_SLIPCASE_FOIL,
                        x = 0.04f, y = 0.18f, w = 0.92f, h = 0.48f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.14f, 0.125f, 0.72f, 0.038f, size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.675f, 0.84f, 0.10f, size = 76f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER),
                    SlotBox(PostSlots.BUTTON, 0.24f, 0.80f, 0.52f, 0.055f, size = 28f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.COLLECTOR_SLIPCASE_FOIL,
                        x = 0.06f, y = 0.12f, w = 0.88f, h = 0.60f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.12f, 0.055f, 0.76f, 0.04f, size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT, centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.08f, 0.735f, 0.84f, 0.11f, size = 72f, font = PostFont.DISPLAY, tone = PostTone.TEXT, centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER),
                    SlotBox(PostSlots.BUTTON, 0.30f, 0.865f, 0.40f, 0.06f, size = 28f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                decor = listOf(
                    DecorBox(
                        shape = DecorShape.COLLECTOR_SLIPCASE_FOIL,
                        x = 0.42f, y = 0.07f, w = 0.54f, h = 0.86f,
                        tone = PostTone.ACCENT, secondaryTone = PostTone.DEEP
                    )
                ),
                slots = listOf(
                    SlotBox(PostSlots.EYEBROW, 0.06f, 0.20f, 0.34f, 0.05f, size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f),
                    SlotBox(PostSlots.HEADLINE, 0.06f, 0.28f, 0.34f, 0.36f, size = 84f, font = PostFont.DISPLAY, tone = PostTone.TEXT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.94f),
                    SlotBox(PostSlots.BUTTON, 0.06f, 0.70f, 0.30f, 0.085f, size = 28f, font = PostFont.BOLD, tone = PostTone.DARK, centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT)
                )
            )
        )
    }
)
