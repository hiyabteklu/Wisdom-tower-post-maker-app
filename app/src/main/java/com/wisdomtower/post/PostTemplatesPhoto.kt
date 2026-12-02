package com.wisdomtower.post

/**
 * Family 3 — Photo & Editorial (8 templates: photo-floor, photo-behind, photo-polaroid, photo-triptych,
 * photo-cover, photo-tag, photo-testimonial, photo-idcard).
 * Built for 4:3, 9:16, and 16:9 using PostSize.pick3.
 */
internal val PhotoTemplates: List<PostTemplateSpec> = listOf(
    // 1. photo-floor — 3D Magnifying Lens Sheet (2 photo slots)
    PostTemplateSpec(
        id = "photo-floor",
        name = "3D Magnifying Lens Sheet",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "DEEP CONCEPT FOCUS",
            PostSlots.HEADLINE to "Zoom into every tricky exam diagram & step.",
            PostSlots.BODY to "Insert your full study sheet and a zoomed key detail inside the 3D optical lens."
        ),
        looks = listOf(
            TemplateLook("Optical cyan", "#38BDF8", "#050B16", PostBase.DARK),
            TemplateLook("Cinema gold", "#F59E0B", "#05070C", PostBase.DARK),
            TemplateLook("Emerald dusk", "#10B981", "#040B09", PostBase.DARK),
            TemplateLook("Academic ivory", "#2563EB", "#F8FAFC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.04f, 0.08f, 0.92f, 0.54f, PostTone.ACCENT, variant = 22, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.64f, 0.88f, 0.25f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.64f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.665f, w = 0.44f, h = 0.040f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.12f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.715f, w = 0.80f, h = 0.095f,
                        size = 46f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.815f, w = 0.80f, h = 0.055f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.03f, 0.10f, 0.50f, 0.78f, PostTone.ACCENT, variant = 22, panel = true),
                    DecorBox(DecorShape.BAR, 0.56f, 0.64f, 0.20f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.56f, y = 0.18f, w = 0.36f, h = 0.048f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.12f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.56f, y = 0.26f, w = 0.38f, h = 0.34f,
                        size = 50f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.56f, y = 0.67f, w = 0.38f, h = 0.15f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.03f, 0.08f, 0.48f, 0.82f, PostTone.ACCENT, variant = 22, panel = true),
                    DecorBox(DecorShape.BAR, 0.54f, 0.64f, 0.20f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.54f, y = 0.16f, w = 0.34f, h = 0.052f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.12f,
                        chip = PostTone.ACCENT
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.54f, y = 0.24f, w = 0.40f, h = 0.36f,
                        size = 52f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.54f, y = 0.67f, w = 0.40f, h = 0.16f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            )
        )
    },

    // 2. photo-behind (17/70) — Idea 6: Half-Subject / Half-Word Split Silhouette ("Cybernetic Split Mask")
    PostTemplateSpec(
        id = "photo-behind",
        name = "Cybernetic Split Mask",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "UNSTOPPABLE",
            PostSlots.EYEBROW to "SPLIT-SILHOUETTE · ድርብ ማንነት",
            PostSlots.HEADLINE to "HALF HUMAN. HALF PURE FOCUS.",
            PostSlots.BODY to "Left half renders your crisp portrait cutout; right half transforms the exact silhouette contour into stacked kinetic typography."
        ),
        looks = listOf(
            TemplateLook("Cyber amber", "#F59E0B", "#060911", PostBase.DARK),
            TemplateLook("Laser crimson", "#F43F5E", "#0C0509", PostBase.DARK),
            TemplateLook("Neon cyan", "#38BDF8", "#050A14", PostBase.DARK),
            TemplateLook("Emerald split", "#10B981", "#040E0A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.14f, 0.14f, 0.72f, 0.50f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.CYBERNETIC_SPLIT_MASK, 0.05f, 0.12f, 0.90f, 0.54f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.68f, 0.88f, 0.21f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.68f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.08f, y = 0.07f, w = 0.68f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.50f, y = 0.14f, w = 0.42f, h = 0.48f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.705f, w = 0.80f, h = 0.095f,
                        size = 58f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.808f, w = 0.80f, h = 0.062f,
                        size = 32f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.14f, 0.12f, 0.72f, 0.52f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.CYBERNETIC_SPLIT_MASK, 0.05f, 0.10f, 0.90f, 0.55f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.67f, 0.88f, 0.21f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.67f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.06f, y = 0.055f, w = 0.66f, h = 0.038f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.50f, y = 0.12f, w = 0.42f, h = 0.50f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.695f, w = 0.80f, h = 0.095f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.798f, w = 0.80f, h = 0.064f,
                        size = 32f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.06f, 0.12f, 0.44f, 0.76f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.CYBERNETIC_SPLIT_MASK, 0.04f, 0.10f, 0.48f, 0.78f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.16f, 0.40f, 0.68f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.16f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.28f, y = 0.12f, w = 0.24f, h = 0.74f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.22f, w = 0.34f, h = 0.048f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.30f, w = 0.34f, h = 0.28f,
                        size = 60f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.62f, w = 0.34f, h = 0.16f,
                        size = 32f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            )
        )
    },

    // 3. photo-polaroid — Analog Contact Sheet & Red Wax ("Magnum Photographer's Desk")
    PostTemplateSpec(
        id = "photo-polaroid",
        name = "Analog Contact Sheet & Red Wax",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "DARKROOM PROOF · FRAME 36A",
            PostSlots.HEADLINE to "Captured moments that stay with us long after.",
            PostSlots.BODY to "35mm contact proof strip with amber Kodak rebate codes and a hand-drawn red wax proof circle."
        ),
        looks = listOf(
            TemplateLook("Warm studio", "#F59E0B", "#0A0E17", PostBase.DARK),
            TemplateLook("Archival board", "#D97706", "#F4EFE6", PostBase.LIGHT),
            TemplateLook("Sage darkroom", "#10B981", "#06120E", PostBase.DARK),
            TemplateLook("Crimson proof", "#E11D48", "#0F070A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ANALOG_CONTACT_WAX, 0.06f, 0.09f, 0.88f, 0.52f, PostTone.PAPER, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.64f, 0.88f, 0.24f, PostTone.DEEP, alpha = 240, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.64f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.665f, w = 0.80f, h = 0.038f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.71f, w = 0.80f, h = 0.095f,
                        size = 56f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.812f, w = 0.80f, h = 0.058f,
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
                    DecorBox(DecorShape.ANALOG_CONTACT_WAX, 0.05f, 0.11f, 0.49f, 0.75f, PostTone.PAPER, panel = true),
                    DecorBox(DecorShape.CARD, 0.57f, 0.16f, 0.38f, 0.66f, PostTone.DEEP, alpha = 240, panel = true),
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
                        size = 56f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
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
                    DecorBox(DecorShape.ANALOG_CONTACT_WAX, 0.05f, 0.10f, 0.47f, 0.77f, PostTone.PAPER, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.68f, PostTone.DEEP, alpha = 240, panel = true),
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
                        size = 56f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 1.04f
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
    },

    // 4. photo-triptych — Offset Slice Displacement ("Kinetic Shutter Cut")
    PostTemplateSpec(
        id = "photo-triptych",
        name = "Offset Slice Displacement",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "KINETIC SHUTTER · 5-BLADE CUT",
            PostSlots.HEADLINE to "One moment refracted through five displaced shutter blades.",
            PostSlots.BODY to "Diagonal camera-shutter cuts offset your photograph with cast shadows and glass bevels."
        ),
        looks = listOf(
            TemplateLook("Shutter gold", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Museum paper", "#B45309", "#FAF6EE", PostBase.LIGHT),
            TemplateLook("Teal cinema", "#14B8A6", "#051012", PostBase.DARK),
            TemplateLook("Crimson blade", "#E11D48", "#0D0609", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.OFFSET_SLICE_SHUTTER, 0.06f, 0.10f, 0.88f, 0.49f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.BAR, 0.07f, 0.61f, 0.22f, 0.006f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.07f, y = 0.63f, w = 0.72f, h = 0.038f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.07f, y = 0.68f, w = 0.86f, h = 0.11f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.05f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.07f, y = 0.802f, w = 0.86f, h = 0.072f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.OFFSET_SLICE_SHUTTER, 0.06f, 0.09f, 0.88f, 0.49f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.60f, 0.18f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.06f, y = 0.62f, w = 0.68f, h = 0.040f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.06f, y = 0.67f, w = 0.88f, h = 0.11f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.05f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.06f, y = 0.795f, w = 0.88f, h = 0.072f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                decor = listOf(
                    DecorBox(DecorShape.OFFSET_SLICE_SHUTTER, 0.05f, 0.11f, 0.51f, 0.75f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.BAR, 0.60f, 0.22f, 0.14f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.60f, y = 0.25f, w = 0.34f, h = 0.048f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.60f, y = 0.32f, w = 0.34f, h = 0.28f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.05f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.60f, y = 0.62f, w = 0.34f, h = 0.18f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            )
        )
    },

    // 5. photo-cover — Magazine cover
    PostTemplateSpec(
        id = "photo-cover",
        name = "Magazine cover",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "WISDOM",
            PostSlots.EYEBROW to "ISSUE 24 · SPECIAL EDITION",
            PostSlots.HEADLINE to "The Architecture of Deep Learning",
            PostSlots.BODY to "Inside: How small teams build enduring educational institutions."
        ),
        looks = listOf(
            TemplateLook("Gold masthead", "#F59E0B", "#07090F", PostBase.DARK),
            TemplateLook("Time crimson", "#EF4444", "#090608", PostBase.DARK),
            TemplateLook("Ivory masthead", "#FAF5EC", "#0B0F17", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.FRAME, 0.035f, 0.035f, 0.93f, 0.93f, PostTone.ACCENT, alpha = 210, panel = true),
                    DecorBox(DecorShape.LINE, 0.07f, 0.25f, 0.86f, 0.002f, PostTone.LIGHT, alpha = 150, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.07f, w = 0.88f, h = 0.17f,
                        size = 180f, font = PostFont.SERIF, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.04f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.08f, y = 0.27f, w = 0.84f, h = 0.035f,
                        size = 19f, font = PostFont.BOLD, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.64f, w = 0.84f, h = 0.14f,
                        size = 50f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.BOTTOM, leading = 1.03f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.08f, y = 0.79f, w = 0.84f, h = 0.09f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f,
                        shadow = TextShadow(strength = 70, mode = ShadowMode.SOFT)
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.FRAME, 0.035f, 0.04f, 0.93f, 0.92f, PostTone.ACCENT, alpha = 210, panel = true),
                    DecorBox(DecorShape.LINE, 0.07f, 0.27f, 0.86f, 0.002f, PostTone.LIGHT, alpha = 150, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.07f, w = 0.88f, h = 0.19f,
                        size = 180f, font = PostFont.SERIF, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.04f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.08f, y = 0.29f, w = 0.84f, h = 0.04f,
                        size = 18f, font = PostFont.BOLD, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.62f, w = 0.84f, h = 0.15f,
                        size = 46f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.BOTTOM, leading = 1.03f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.08f, y = 0.78f, w = 0.84f, h = 0.09f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f,
                        shadow = TextShadow(strength = 70, mode = ShadowMode.SOFT)
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.FRAME, 0.03f, 0.04f, 0.94f, 0.92f, PostTone.ACCENT, alpha = 210, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.08f, w = 0.88f, h = 0.20f,
                        size = 180f, font = PostFont.SERIF, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.04f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.06f, y = 0.52f, w = 0.40f, h = 0.05f,
                        size = 19f, font = PostFont.BOLD, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.06f, y = 0.59f, w = 0.72f, h = 0.17f,
                        size = 46f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.BOTTOM, leading = 1.03f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.06f, y = 0.77f, w = 0.72f, h = 0.09f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP,
                        shadow = TextShadow(strength = 70, mode = ShadowMode.SOFT)
                    )
                )
            )
        )
    },

    // 6. photo-cornerpeel (21/70) — Idea 7: 4-Wall Perspective Word Tunnel ("Infinite Corridor")
    PostTemplateSpec(
        id = "photo-cornerpeel",
        name = "Infinite Word Corridor",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.WORD to "BREAKTHROUGH",
            PostSlots.EYEBROW to "3D PERSPECTIVE TUNNEL · አዲስ ምዕራፍ",
            PostSlots.HEADLINE to "WALK THROUGH THE NOISE INTO MASTERY.",
            PostSlots.BODY to "Four perspective-warped typographic walls converge into your illuminated portal photo and cutout subject.",
            PostSlots.BUTTON to "ENTER NOW"
        ),
        looks = listOf(
            TemplateLook("Corridor amber", "#F59E0B", "#05070E", PostBase.DARK),
            TemplateLook("Portal cyan", "#38BDF8", "#040914", PostBase.DARK),
            TemplateLook("Vault emerald", "#10B981", "#04110C", PostBase.DARK),
            TemplateLook("Neon crimson", "#F43F5E", "#120509", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.24f, 0.19f, 0.52f, 0.44f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.INFINITE_WORD_CORRIDOR, 0.04f, 0.08f, 0.92f, 0.56f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.007f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.10f, w = 0.88f, h = 0.52f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.682f, w = 0.80f, h = 0.034f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.722f, w = 0.80f, h = 0.086f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.814f, w = 0.56f, h = 0.060f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.68f, y = 0.822f, w = 0.22f, h = 0.046f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.24f, 0.16f, 0.52f, 0.46f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.INFINITE_WORD_CORRIDOR, 0.05f, 0.07f, 0.90f, 0.56f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.65f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.65f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.08f, w = 0.88f, h = 0.54f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.672f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.715f, w = 0.80f, h = 0.086f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.806f, w = 0.56f, h = 0.062f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.68f, y = 0.812f, w = 0.22f, h = 0.050f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.14f, 0.20f, 0.28f, 0.62f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.INFINITE_WORD_CORRIDOR, 0.04f, 0.09f, 0.48f, 0.80f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.14f, 0.40f, 0.72f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.14f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.09f, w = 0.48f, h = 0.80f,
                        size = 120f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.20f, w = 0.34f, h = 0.048f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.27f, w = 0.34f, h = 0.28f,
                        size = 62f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.57f, w = 0.34f, h = 0.14f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.58f, y = 0.73f, w = 0.24f, h = 0.070f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            )
        )
    },

    // 7. photo-voiceframe (22/70) — Idea 8: Shattered Floating Glass Shards ("Zero-Gravity Refracted Photo")
    PostTemplateSpec(
        id = "photo-voiceframe",
        name = "Zero-Gravity Glass Shards",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "SHATTER",
            PostSlots.EYEBROW to "REFRACTED REALITY · 7 GLASS SHARDS",
            PostSlots.HEADLINE to "BREAK OLD PATTERNS INTO SHARP CLARITY.",
            PostSlots.BODY to "Your photograph explodes into 7 floating glass shards with 3D crystal bevels weaving behind and in front of your hero word."
        ),
        looks = listOf(
            TemplateLook("Crystal cyan", "#38BDF8", "#050B16", PostBase.DARK),
            TemplateLook("Gold refraction", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Emerald shard", "#10B981", "#05100C", PostBase.DARK),
            TemplateLook("Crimson glass", "#F43F5E", "#10060A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ZERO_GRAVITY_GLASS_SHARDS, 0.04f, 0.08f, 0.92f, 0.56f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.23f, PostTone.DEEP, alpha = 240, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.20f, w = 0.88f, h = 0.30f,
                        size = 180f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.685f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.728f, w = 0.80f, h = 0.088f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.822f, w = 0.80f, h = 0.056f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ZERO_GRAVITY_GLASS_SHARDS, 0.04f, 0.08f, 0.92f, 0.56f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.18f, w = 0.88f, h = 0.34f,
                        size = 180f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.682f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.725f, w = 0.80f, h = 0.088f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.818f, w = 0.80f, h = 0.056f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ZERO_GRAVITY_GLASS_SHARDS, 0.03f, 0.08f, 0.50f, 0.82f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.14f, 0.40f, 0.72f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.14f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.28f, w = 0.48f, h = 0.34f,
                        size = 180f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.20f, w = 0.34f, h = 0.052f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.14f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.28f, w = 0.34f, h = 0.32f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.64f, w = 0.34f, h = 0.16f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            )
        )
    },

    // 8. photo-gueststage — Orbital Halo Type (Batch 2 replacement: 3D curved text ring weaving behind + over cutout)
    PostTemplateSpec(
        id = "photo-gueststage",
        name = "Orbital Halo Type",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.WORD, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "KEYNOTE MASTERCLASS · LIVE",
            PostSlots.WORD to "WISDOM TOWER · 2026 · LIVE",
            PostSlots.HEADLINE to "PROF. YONATAN",
            PostSlots.BODY to "Insert any BG-removed portrait — the 3D orbital text ring weaves behind and right in front of your subject."
        ),
        looks = listOf(
            TemplateLook("Keynote gold", "#F59E0B", "#060810", PostBase.DARK),
            TemplateLook("Cobalt orbit", "#38BDF8", "#050A15", PostBase.DARK),
            TemplateLook("Emerald summit", "#10B981", "#040E0A", PostBase.DARK),
            TemplateLook("Editorial light", "#D97706", "#FAF6EE", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.14f, 0.24f, 0.72f, 0.50f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ORBITAL_HALO, 0.04f, 0.22f, 0.92f, 0.50f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.ORBITAL_HALO, 0.04f, 0.22f, 0.92f, 0.50f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.12f, y = 0.12f, w = 0.76f, h = 0.040f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.36f, w = 0.88f, h = 0.18f,
                        size = 44f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.75f, w = 0.84f, h = 0.075f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.12f, y = 0.83f, w = 0.76f, h = 0.065f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.08f, 0.14f, 0.44f, 0.76f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ORBITAL_HALO, 0.02f, 0.14f, 0.54f, 0.72f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.ORBITAL_HALO, 0.02f, 0.14f, 0.54f, 0.72f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true),
                    DecorBox(DecorShape.BAR, 0.58f, 0.62f, 0.22f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.02f, y = 0.36f, w = 0.54f, h = 0.22f,
                        size = 44f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.22f, w = 0.36f, h = 0.048f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.29f, w = 0.36f, h = 0.30f,
                        size = 70f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.66f, w = 0.36f, h = 0.16f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutout = CutoutBox(0.07f, 0.12f, 0.42f, 0.80f),
                cutoutShowDefault = true,
                decor = listOf(
                    DecorBox(DecorShape.ORBITAL_HALO, 0.02f, 0.12f, 0.50f, 0.76f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.ORBITAL_HALO, 0.02f, 0.12f, 0.50f, 0.76f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.62f, 0.22f, 0.010f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.02f, y = 0.36f, w = 0.50f, h = 0.22f,
                        size = 44f, font = PostFont.DISPLAY, tone = PostTone.ACCENT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.55f, y = 0.20f, w = 0.39f, h = 0.052f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.55f, y = 0.28f, w = 0.39f, h = 0.31f,
                        size = 74f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.55f, y = 0.66f, w = 0.39f, h = 0.16f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            )
        )
    },

    // 9. photo-duo (24/70) — Idea 9: X-Ray Negative Inversion Band ("Thermal Reality Strip")
    PostTemplateSpec(
        id = "photo-duo",
        name = "Thermal Reality Strip",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "UNFILTERED",
            PostSlots.EYEBROW to "X-RAY INVERSION · እውነታን ማየት",
            PostSlots.HEADLINE to "SEE THROUGH EVERY SURFACE DISTRACTION.",
            PostSlots.BODY to "An angled X-Ray negative inversion band slices across your portrait and cutout while your hero word punches through in reverse."
        ),
        looks = listOf(
            TemplateLook("X-Ray cyan", "#38BDF8", "#050A14", PostBase.DARK),
            TemplateLook("Thermal amber", "#F59E0B", "#080705", PostBase.DARK),
            TemplateLook("Infrared crimson", "#F43F5E", "#100508", PostBase.DARK),
            TemplateLook("Night-vision lime", "#10B981", "#040F0A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.18f, 0.12f, 0.64f, 0.50f, rimTone = PostTone.ACCENT, shadow = true),
                decor = listOf(
                    DecorBox(DecorShape.THERMAL_REALITY_STRIP, 0.05f, 0.09f, 0.90f, 0.55f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.26f, w = 0.88f, h = 0.20f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.DARK,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.684f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.726f, w = 0.80f, h = 0.088f,
                        size = 58f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.820f, w = 0.80f, h = 0.058f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.18f, 0.10f, 0.64f, 0.52f, rimTone = PostTone.ACCENT, shadow = true),
                decor = listOf(
                    DecorBox(DecorShape.THERMAL_REALITY_STRIP, 0.05f, 0.08f, 0.90f, 0.56f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.25f, w = 0.88f, h = 0.20f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.DARK,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.682f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.724f, w = 0.80f, h = 0.088f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.818f, w = 0.80f, h = 0.058f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.08f, 0.12f, 0.40f, 0.76f, rimTone = PostTone.ACCENT, shadow = true),
                decor = listOf(
                    DecorBox(DecorShape.THERMAL_REALITY_STRIP, 0.04f, 0.09f, 0.48f, 0.80f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.70f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.36f, w = 0.48f, h = 0.24f,
                        size = 160f, font = PostFont.DISPLAY, tone = PostTone.DARK,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.22f, w = 0.34f, h = 0.048f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.30f, w = 0.34f, h = 0.30f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.64f, w = 0.34f, h = 0.16f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            )
        )
    },

    // 10. photo-glass — Full photo with a frosted card at the bottom
    PostTemplateSpec(
        id = "photo-glass",
        name = "Frosted glass card",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "SPOTLIGHT · ትኩረት",
            PostSlots.HEADLINE to "Clarity floats over every full-bleed photograph.",
            PostSlots.BODY to "A luminous frosted glass card keeps both Amharic and English effortless to read.",
            PostSlots.BUTTON to "EXPLORE NOW"
        ),
        looks = listOf(
            TemplateLook("Frosted cyan", "#38BDF8", "#07101C", PostBase.DARK),
            TemplateLook("Frosted gold", "#F59E0B", "#090B12", PostBase.DARK),
            TemplateLook("Frosted mint", "#10B981", "#05110E", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.CARD, 0.06f, 0.56f, 0.88f, 0.31f, PostTone.DEEP, alpha = 195, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.585f, w = 0.52f, h = 0.038f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL, tracking = 0.12f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.632f, w = 0.80f, h = 0.108f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.748f, w = 0.80f, h = 0.062f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.10f, y = 0.818f, w = 0.44f, h = 0.042f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.CARD, 0.06f, 0.55f, 0.88f, 0.32f, PostTone.DEEP, alpha = 195, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.575f, w = 0.50f, h = 0.040f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL, tracking = 0.12f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.625f, w = 0.80f, h = 0.11f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.742f, w = 0.80f, h = 0.062f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.10f, y = 0.812f, w = 0.42f, h = 0.044f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                decor = listOf(
                    DecorBox(DecorShape.CARD, 0.06f, 0.46f, 0.88f, 0.40f, PostTone.DEEP, alpha = 195, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.09f, y = 0.49f, w = 0.44f, h = 0.048f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL, tracking = 0.12f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.09f, y = 0.55f, w = 0.62f, h = 0.16f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.09f, y = 0.72f, w = 0.62f, h = 0.10f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.73f, y = 0.64f, w = 0.18f, h = 0.08f,
                        size = 28f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            )
        )
    },

    // 11. photo-magazine (26/70) — Idea 10: Interlaced Photo & Word Venetian Slices ("Alternating Strip Weave")
    PostTemplateSpec(
        id = "photo-magazine",
        name = "Alternating Strip Weave",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "INTERLOCK",
            PostSlots.EYEBROW to "VENETIAN STRIP WEAVE · ጥበብ",
            PostSlots.HEADLINE to "WHERE PHOTOGRAPHY AND WORDS WEAVE AS ONE.",
            PostSlots.BODY to "Nine vertical Venetian slices interlace your photograph over and under a high-contrast typographic poster wall."
        ),
        looks = listOf(
            TemplateLook("Venetian gold", "#F59E0B", "#070910", PostBase.DARK),
            TemplateLook("Weave cyan", "#38BDF8", "#060B14", PostBase.DARK),
            TemplateLook("Emerald loom", "#10B981", "#050E0B", PostBase.DARK),
            TemplateLook("Crimson editorial", "#F43F5E", "#0F060A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ALTERNATING_STRIP_WEAVE, 0.05f, 0.09f, 0.90f, 0.55f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.23f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.14f, w = 0.88f, h = 0.44f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.684f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.726f, w = 0.80f, h = 0.088f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.820f, w = 0.80f, h = 0.058f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ALTERNATING_STRIP_WEAVE, 0.05f, 0.08f, 0.90f, 0.56f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.12f, w = 0.88f, h = 0.46f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.682f, w = 0.80f, h = 0.036f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.724f, w = 0.80f, h = 0.088f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.98f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.818f, w = 0.80f, h = 0.058f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.ALTERNATING_STRIP_WEAVE, 0.04f, 0.10f, 0.49f, 0.78f, PostTone.ACCENT, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.70f, PostTone.DEEP, alpha = 238, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.10f, w = 0.49f, h = 0.78f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, drawnByDecor = true
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.22f, w = 0.34f, h = 0.048f,
                        size = 24f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.30f, w = 0.34f, h = 0.30f,
                        size = 62f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.64f, w = 0.34f, h = 0.16f,
                        size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            )
        )
    }
)
