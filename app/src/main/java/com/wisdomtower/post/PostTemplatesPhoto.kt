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

    // 2. photo-behind — Words behind subject
    PostTemplateSpec(
        id = "photo-behind",
        name = "Words behind subject",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "VISION",
            PostSlots.EYEBROW to "MAGAZINE COVER",
            PostSlots.HEADLINE to "Step into the frame and let the story speak.",
            PostSlots.BODY to "Add a cut-out PNG in the Photo tab so your hero word sits right behind the subject."
        ),
        looks = listOf(
            TemplateLook("Cover gold", "#F59E0B", "#070910", PostBase.DARK),
            TemplateLook("Vogue crimson", "#E11D48", "#0D0609", PostBase.DARK),
            TemplateLook("Studio ice", "#38BDF8", "#070D17", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.15f, y = 0.10f, w = 0.70f, h = 0.04f,
                        size = 21f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.14f, w = 0.92f, h = 0.34f,
                        size = 320f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.68f, w = 0.84f, h = 0.12f,
                        size = 44f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.BOTTOM, leading = 1.05f,
                        shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.81f, w = 0.80f, h = 0.08f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.20f, y = 0.10f, w = 0.60f, h = 0.045f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.15f, w = 0.92f, h = 0.42f,
                        size = 330f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.67f, w = 0.84f, h = 0.12f,
                        size = 42f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.BOTTOM, leading = 1.05f,
                        shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.80f, w = 0.80f, h = 0.08f,
                        size = 23f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                photo = PostPhotoArea(0f, 0f, 1f, 1f, fadeBottom = true),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.25f, y = 0.10f, w = 0.50f, h = 0.05f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f,
                        shadow = TextShadow(strength = 60, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.04f, y = 0.15f, w = 0.92f, h = 0.45f,
                        size = 340f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER,
                        tracking = -0.02f, shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.12f, y = 0.68f, w = 0.76f, h = 0.11f,
                        size = 40f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.BOTTOM,
                        shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.16f, y = 0.80f, w = 0.68f, h = 0.08f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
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

    // 6. photo-cornerpeel — Chiaroscuro Rim-Light Reveal ("Submerged Silhouette")
    PostTemplateSpec(
        id = "photo-cornerpeel",
        name = "Chiaroscuro Rim-Light Reveal",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.EYEBROW to "TENEBRISM STAGE · A24 RIM LIGHT",
            PostSlots.HEADLINE to "STEP OUT OF THE SHADOWS.",
            PostSlots.BODY to "Caravaggio keyhole arch with burning amber rim-light halo and emergent obsidian shadow.",
            PostSlots.BUTTON to "EXPLORE NOW"
        ),
        looks = listOf(
            TemplateLook("A24 amber rim", "#F59E0B", "#05070E", PostBase.DARK),
            TemplateLook("Obsidian violet", "#A855F7", "#080614", PostBase.DARK),
            TemplateLook("Midnight emerald", "#10B981", "#04120D", PostBase.DARK),
            TemplateLook("Deep crimson", "#F43F5E", "#14050A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.18f, 0.14f, 0.64f, 0.46f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = false,
                decor = listOf(
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.08f, 0.08f, 0.84f, 0.54f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.08f, 0.08f, 0.84f, 0.54f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.08f, y = 0.59f, w = 0.84f, h = 0.036f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.08f, y = 0.635f, w = 0.84f, h = 0.13f,
                        size = 72f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.94f,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.08f, y = 0.775f, w = 0.60f, h = 0.068f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.70f, y = 0.785f, w = 0.22f, h = 0.046f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.18f, 0.12f, 0.64f, 0.46f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = false,
                decor = listOf(
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.10f, 0.07f, 0.80f, 0.52f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.10f, 0.07f, 0.80f, 0.52f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.07f, y = 0.56f, w = 0.86f, h = 0.040f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.07f, y = 0.61f, w = 0.86f, h = 0.135f,
                        size = 68f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.94f,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.07f, y = 0.76f, w = 0.60f, h = 0.08f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.70f, y = 0.775f, w = 0.23f, h = 0.056f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutout = CutoutBox(0.08f, 0.12f, 0.38f, 0.74f, rimTone = PostTone.ACCENT, shadow = true),
                cutoutShowDefault = false,
                decor = listOf(
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.05f, 0.08f, 0.44f, 0.80f, PostTone.ACCENT, layer = DecorLayer.BEHIND_PHOTO, panel = true),
                    DecorBox(DecorShape.CHIAROSCURO_RIM_REVEAL, 0.05f, 0.08f, 0.44f, 0.80f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.53f, y = 0.18f, w = 0.40f, h = 0.048f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.53f, y = 0.25f, w = 0.41f, h = 0.30f,
                        size = 72f, font = PostFont.DISPLAY, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.94f,
                        shadow = TextShadow(strength = 65, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.53f, y = 0.58f, w = 0.41f, h = 0.13f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    ),
                    SlotBox(
                        slot = PostSlots.BUTTON,
                        x = 0.53f, y = 0.74f, w = 0.24f, h = 0.072f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.DARK,
                        centered = true, caps = true, fit = FitMode.FILL, chip = PostTone.ACCENT, maxLines = 1
                    )
                )
            )
        )
    },

    // 7. photo-voiceframe — 3D Video Lecture Player (2 photo slots)
    PostTemplateSpec(
        id = "photo-voiceframe",
        name = "3D Video Lecture Player",
        family = "Photo",
        slots = listOf(PostSlots.HEADLINE, PostSlots.EYEBROW, PostSlots.BODY),
        sample = mapOf(
            PostSlots.HEADLINE to "HD VIDEO LECTURES.",
            PostSlots.EYEBROW to "CHAPTER-BY-CHAPTER WALKTHROUGHS",
            PostSlots.BODY to "Stream bite-sized exam tutorials with synced summary notes & offline playback."
        ),
        looks = listOf(
            TemplateLook("Cobalt lecture", "#38BDF8", "#050B16", PostBase.DARK),
            TemplateLook("Gold stage", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Emerald trust", "#10B981", "#05100C", PostBase.DARK),
            TemplateLook("Editorial cream", "#B45309", "#FAF5EC", PostBase.LIGHT)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.04f, 0.09f, 0.92f, 0.53f, PostTone.ACCENT, variant = 20, panel = true),
                    DecorBox(DecorShape.CARD, 0.06f, 0.64f, 0.88f, 0.25f, PostTone.DEEP, alpha = 240, panel = true),
                    DecorBox(DecorShape.BAR, 0.06f, 0.64f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.665f, w = 0.80f, h = 0.040f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.10f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.715f, w = 0.80f, h = 0.095f,
                        size = 56f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.815f, w = 0.80f, h = 0.055f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.03f, 0.10f, 0.50f, 0.78f, PostTone.ACCENT, variant = 20, panel = true),
                    DecorBox(DecorShape.CARD, 0.55f, 0.16f, 0.40f, 0.68f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.55f, 0.16f, 0.40f, 0.008f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.58f, y = 0.21f, w = 0.34f, h = 0.050f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.10f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.58f, y = 0.29f, w = 0.34f, h = 0.30f,
                        size = 64f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.58f, y = 0.63f, w = 0.34f, h = 0.16f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.DEVICE_3D, 0.03f, 0.08f, 0.48f, 0.82f, PostTone.ACCENT, variant = 20, panel = true),
                    DecorBox(DecorShape.CARD, 0.53f, 0.14f, 0.42f, 0.72f, PostTone.DEEP, alpha = 235, panel = true),
                    DecorBox(DecorShape.BAR, 0.53f, 0.14f, 0.42f, 0.009f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.56f, y = 0.20f, w = 0.36f, h = 0.055f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.10f
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.56f, y = 0.28f, w = 0.36f, h = 0.32f,
                        size = 68f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.56f, y = 0.64f, w = 0.36f, h = 0.16f,
                        size = 22f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP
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

    // 9. photo-duo — Out-of-Bounds Frame Breaker (Batch 1 replacement: cutout breaking past geometric portal frame)
    PostTemplateSpec(
        id = "photo-duo",
        name = "Frame Breaker",
        family = "Photo",
        slots = listOf(PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.EYEBROW to "BREAK THE FRAME · 3D DEPTH",
            PostSlots.HEADLINE to "STEP BEYOND LIMITS.",
            PostSlots.BODY to "Drop a backdrop photo inside the frame and let your BG-removed cutout break right over the border."
        ),
        looks = listOf(
            TemplateLook("Gold monolith", "#F59E0B", "#070A12", PostBase.DARK),
            TemplateLook("Gallery ivory", "#2563EB", "#F8F6F0", PostBase.LIGHT),
            TemplateLook("Emerald portal", "#10B981", "#05100D", PostBase.DARK),
            TemplateLook("Electric violet", "#A855F7", "#090614", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_LEFT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.18f, 0.14f, 0.64f, 0.50f, rimTone = PostTone.ACCENT, shadow = true),
                photo = PostPhotoArea(0.12f, 0.24f, 0.76f, 0.38f, corner = 0.03f, dim = 40, innerShadow = true, lightSpill = true),
                decor = listOf(
                    DecorBox(DecorShape.PORTAL_FRAME_BREAKER, 0.12f, 0.24f, 0.76f, 0.38f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO),
                    DecorBox(DecorShape.BAR, 0.10f, 0.675f, 0.18f, 0.006f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.695f, w = 0.80f, h = 0.036f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.738f, w = 0.80f, h = 0.095f,
                        size = 66f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.10f, y = 0.838f, w = 0.80f, h = 0.055f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.16f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.08f, 0.10f, 0.44f, 0.74f, rimTone = PostTone.ACCENT, shadow = true),
                photo = PostPhotoArea(0.07f, 0.24f, 0.45f, 0.58f, corner = 0.03f, dim = 40, innerShadow = true, lightSpill = true),
                decor = listOf(
                    DecorBox(DecorShape.PORTAL_FRAME_BREAKER, 0.07f, 0.24f, 0.45f, 0.58f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO),
                    DecorBox(DecorShape.BAR, 0.57f, 0.26f, 0.14f, 0.008f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.57f, y = 0.29f, w = 0.36f, h = 0.044f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.57f, y = 0.35f, w = 0.37f, h = 0.28f,
                        size = 66f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.57f, y = 0.65f, w = 0.36f, h = 0.16f,
                        size = 24f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                cutoutShowDefault = true,
                cutout = CutoutBox(0.07f, 0.08f, 0.40f, 0.78f, rimTone = PostTone.ACCENT, shadow = true),
                photo = PostPhotoArea(0.06f, 0.22f, 0.42f, 0.62f, corner = 0.03f, dim = 40, innerShadow = true, lightSpill = true),
                decor = listOf(
                    DecorBox(DecorShape.PORTAL_FRAME_BREAKER, 0.06f, 0.22f, 0.42f, 0.62f, PostTone.ACCENT, layer = DecorLayer.FRONT_OF_PHOTO),
                    DecorBox(DecorShape.BAR, 0.54f, 0.24f, 0.14f, 0.010f, PostTone.ACCENT)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.54f, y = 0.28f, w = 0.38f, h = 0.048f,
                        size = 20f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.16f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.54f, y = 0.35f, w = 0.40f, h = 0.28f,
                        size = 72f, font = PostFont.DISPLAY, tone = PostTone.TEXT,
                        caps = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 0.96f
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.54f, y = 0.65f, w = 0.38f, h = 0.16f,
                        size = 25f, font = PostFont.REGULAR, tone = PostTone.MUTED,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.18f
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

    // 11. photo-magazine — Chromatic Lenticular Louvers ("Refracted Glass Typography")
    PostTemplateSpec(
        id = "photo-magazine",
        name = "Chromatic Lenticular Louvers",
        family = "Photo",
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY),
        sample = mapOf(
            PostSlots.WORD to "PRISM",
            PostSlots.EYEBROW to "LENTICULAR OPTICS · ጥበብ",
            PostSlots.HEADLINE to "Refracted light. Crystal focus.",
            PostSlots.BODY to "18 cylindrical fluted glass louvers refract your photo with RGB prismatic dispersion around a clear center lens."
        ),
        looks = listOf(
            TemplateLook("Crystal cyan", "#38BDF8", "#060B14", PostBase.DARK),
            TemplateLook("Amber prism", "#F59E0B", "#0A0805", PostBase.DARK),
            TemplateLook("Emerald glass", "#10B981", "#050E0B", PostBase.DARK),
            TemplateLook("Crimson editorial", "#F43F5E", "#0F060A", PostBase.DARK)
        )
    ) { size ->
        size.pick3(
            story = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.CHROMATIC_LENTICULAR_LOUVERS, 0.06f, 0.23f, 0.88f, 0.42f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.08f, w = 0.88f, h = 0.13f,
                        size = 185f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.06f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.10f, y = 0.675f, w = 0.80f, h = 0.036f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.09f, y = 0.72f, w = 0.82f, h = 0.092f,
                        size = 58f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.12f, y = 0.82f, w = 0.76f, h = 0.056f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            standard = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.CHROMATIC_LENTICULAR_LOUVERS, 0.06f, 0.24f, 0.88f, 0.40f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.06f, y = 0.07f, w = 0.88f, h = 0.15f,
                        size = 190f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.06f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.12f, y = 0.66f, w = 0.76f, h = 0.038f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        centered = true, caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.10f, y = 0.708f, w = 0.80f, h = 0.098f,
                        size = 56f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.14f, y = 0.815f, w = 0.72f, h = 0.058f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        centered = true, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            ),
            wide = TemplateLayout(
                base = PostBase.DARK,
                backdrop = Backdrop.SPOT,
                logoAnchor = LogoAnchor.TOP_RIGHT,
                decor = listOf(
                    DecorBox(DecorShape.CHROMATIC_LENTICULAR_LOUVERS, 0.05f, 0.12f, 0.49f, 0.74f, PostTone.ACCENT, panel = true)
                ),
                slots = listOf(
                    SlotBox(
                        slot = PostSlots.WORD,
                        x = 0.57f, y = 0.12f, w = 0.37f, h = 0.20f,
                        size = 180f, font = PostFont.CONDENSED, tone = PostTone.LIGHT,
                        caps = true, fit = FitMode.FILL_WIDTH, anchor = VAnchor.CENTER,
                        tracking = 0.06f, shadow = TextShadow(strength = 75, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.EYEBROW,
                        x = 0.57f, y = 0.35f, w = 0.37f, h = 0.048f,
                        size = 26f, font = PostFont.BOLD, tone = PostTone.ACCENT,
                        caps = true, fit = FitMode.FILL_WIDTH, tracking = 0.18f, maxLines = 1
                    ),
                    SlotBox(
                        slot = PostSlots.HEADLINE,
                        x = 0.57f, y = 0.42f, w = 0.37f, h = 0.22f,
                        size = 58f, font = PostFont.SERIF, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.04f,
                        shadow = TextShadow(strength = 80, mode = ShadowMode.SOFT)
                    ),
                    SlotBox(
                        slot = PostSlots.BODY,
                        x = 0.57f, y = 0.66f, w = 0.37f, h = 0.18f,
                        size = 34f, font = PostFont.REGULAR, tone = PostTone.LIGHT,
                        fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f
                    )
                )
            )
        )
    }
)
