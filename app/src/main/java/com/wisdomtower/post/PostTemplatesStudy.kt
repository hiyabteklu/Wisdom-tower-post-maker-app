package com.wisdomtower.post

/**
 * Chapter summaries (family CHAPTER_FAMILY): six distinct, edge-to-edge physical study sheets (docs/CHAPTER_SUMMARIES_PLAN.md).
 *
 * Each variant represents a different physical stationery & paper architecture rendered edge-to-edge by PostStudyGrid.kt:
 *   1. study-cover     — Left Twisted Twin-Wire Spiral Notebook (warm archival cream paper, 18 metallic twin-loop wire rings, double red margin, highlighter banner)
 *   2. study-list      — Top-Wire Canary Legal Pad (canary yellow legal stock, crimson leatherette stitched head-strip + top spiral wire, pill-badged numbers)
 *   3. study-define    — Cornell 5mm Engineering Graph Grid (cool technical cyan 2D coordinate grid, tinted Cornell cue column, 3-ring binder holes & chrome rings)
 *   4. study-checklist — Sage Exam Clipboard Sheet (botanical mint-sage paper, alternating zebra rows, top metallic clipboard clamp + corner washi tape, tactile checkboxes)
 *   5. study-table     — Stitched Kraft Data Ledger (warm sand/manila ledger paper, top saddle-stitched cloth binding tape + brass grommets, multi-column ledger rules)
 *   6. study-mnemonic  — Twin-Ring Dot-Matrix Flip Card (lavender dot-grid + ruled hybrid pad, grouped top Wire-O twin-ring binding, 3D acronym keycap tiles)
 *
 * Every variant declares every text slot (stPaperLayout appends any undeclared slots) and sets safeFit = false so the paper fills
 * 100% of the canvas edge-to-edge across 4:3, 9:16, and 16:9 for maximum dense-text efficiency.
 */

internal const val CHAPTER_FAMILY = "Chapter summaries"

private val ST_BACKDROP = Backdrop(PostTone.PAPER, PostTone.PAPER, 90f)

private fun <T> PostSize.stPick(wide: T, story: T): T = if (this == PostSize.STORY) story else wide

private fun stTemplate(
    id: String,
    name: String,
    samples: Map<String, String>,
    looks: List<TemplateLook>,
    build: (PostSize) -> TemplateLayout
) = PostTemplateSpec(
    id = id,
    name = name,
    family = CHAPTER_FAMILY,
    samples = samples,
    look = looks.firstOrNull(),
    looks = looks
) { size ->
    build(size).copy(clean = true, safeFit = false)
}

private fun stText(
    slot: String,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    size: Float,
    font: PostFont,
    tone: PostTone,
    centered: Boolean = false,
    caps: Boolean = false
) = SlotBox(
    slot = slot,
    x = x,
    y = y,
    w = w,
    h = h,
    size = when (slot) {
        PostSlots.HEADLINE -> maxOf(size, 0.055f)
        PostSlots.EYEBROW -> maxOf(size, 0.026f)
        PostSlots.NUMBER -> maxOf(size, 0.072f)
        PostSlots.BODY -> maxOf(size, 0.034f)
        PostSlots.BUTTON -> maxOf(size, 0.026f)
        else -> maxOf(size, 0.034f)
    },
    font = font,
    tone = tone,
    centered = centered,
    caps = caps
)

private fun stList(
    slot: String,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    size: Float,
    font: PostFont,
    tone: PostTone,
    style: ListStyle
) = SlotBox(
    slot = slot,
    x = x,
    y = y,
    w = w,
    h = h,
    size = maxOf(size, 0.034f),
    font = font,
    tone = tone,
    centered = false,
    caps = false,
    list = style
)

/**
 * The order in which undeclared slots are appended so switching between the 6 paper designs never hides or drops content.
 */
private val ST_SLOT_ORDER = listOf(
    PostSlots.EYEBROW,
    PostSlots.HEADLINE,
    PostSlots.LIST,
    PostSlots.BODY,
    PostSlots.BUTTON,
    PostSlots.NUMBER
)

private fun stSpareSlot(slot: String): SlotBox =
    if (slot == PostSlots.LIST) {
        stList(slot, .045f, .30f, .93f, .55f, .035f, PostFont.REGULAR, PostTone.TEXT, ListStyle.NONE)
    } else {
        stText(slot, .045f, .30f, .93f, .10f, .035f, PostFont.REGULAR, PostTone.TEXT)
    }

/**
 * Edge-to-edge study layout (`safeFit = false`).
 * Paper stock, ruling/grid lines, margins, and 3D binding hardware are drawn directly by PostStudyGrid so every line,
 * grid cell, checkbox, and header aligns with sub-pixel accuracy to the 36 ruled lines.
 */
private fun stPaperLayout(
    @Suppress("UNUSED_PARAMETER") size: PostSize,
    slots: List<SlotBox>
): TemplateLayout {
    val spare = ST_SLOT_ORDER.filter { name -> slots.none { it.slot == name } }.map { stSpareSlot(it) }
    return TemplateLayout(
        base = PostBase.LIGHT,
        decor = emptyList(),
        slots = slots + spare,
        footerLight = false,
        backdrop = ST_BACKDROP,
        logoAnchor = LogoAnchor.BOTTOM_RIGHT,
        safeFit = false
    )
}

internal val StudyTemplates: List<PostTemplateSpec> = listOf(
    stTemplate(
        id = "study-cover",
        name = "Spiral ring notebook",
        samples = mapOf(
            PostSlots.EYEBROW to "GRADE 9 • GEOGRAPHY",
            PostSlots.HEADLINE to "Climate of Ethiopia",
            PostSlots.BODY to "Key drivers of temperature & rainfall across the horn of Africa:",
            PostSlots.LIST to "Latitude: Tropical sun angle year-round\nAltitude: Highlands cool by 6.5°C per 1,000 m\nITCZ Shift: Controls Kiremt & Belg rain seasons\nTopography: Windward slopes vs rain-shadow valleys",
            PostSlots.BUTTON to "CHAPTER 2 — QUICK REVISION"
        ),
        looks = listOf(
            TemplateLook("Archival Cream", "#D63A46", "#FDF9EE", PostBase.LIGHT),
            TemplateLook("Warm Parchment", "#B45309", "#FBF3DE", PostBase.LIGHT),
            TemplateLook("Midnight Slate", "#38BDF8", "#0F172A", PostBase.DARK)
        ),
        build = ::stCoverLayout
    ),

    stTemplate(
        id = "study-list",
        name = "Top-wire legal pad",
        samples = mapOf(
            PostSlots.EYEBROW to "QUICK REVIEW",
            PostSlots.HEADLINE to "Networking basics",
            PostSlots.LIST to "LAN vs WAN: Local campus link vs global backbone routing\nIP Address: Logical host locator (IPv4 32-bit / IPv6 128-bit)\nMAC Address: Physical 48-bit NIC hardware identifier\nDNS Lookup: Resolves domain names to IP records\nDHCP Lease: Assigns dynamic IP, subnet mask & gateway"
        ),
        looks = listOf(
            TemplateLook("Canary Legal", "#C82829", "#FFF6C2", PostBase.LIGHT),
            TemplateLook("Amber Pad", "#B45309", "#FEF0A8", PostBase.LIGHT),
            TemplateLook("Obsidian Legal", "#FACC15", "#111827", PostBase.DARK)
        ),
        build = ::stListLayout
    ),

    // 3. study-define (51/70) — Idea 14: Moody B&W Base + 3 Floating Full-Color Zoom Loupes with Micro-Labels ("Forensic Callout Satellites")
    PostTemplateSpec(
        id = "study-define",
        name = "Forensic Zoom Loupes",
        family = CHAPTER_FAMILY,
        slots = listOf(PostSlots.WORD, PostSlots.EYEBROW, PostSlots.HEADLINE, PostSlots.BODY, PostSlots.BUTTON),
        sample = mapOf(
            PostSlots.WORD to "CORE FOCUS",
            PostSlots.EYEBROW to "PRECISION OPTICS",
            PostSlots.HEADLINE to "EVERY DETAIL IN FULL COLOR.",
            PostSlots.BODY to "Moody monochrome base image with three floating 1.5x optical zoom loupes revealing full-color details and micro-callout tags.",
            PostSlots.BUTTON to "VERIFIED PROOF"
        ),
        looks = listOf(
            TemplateLook("Forensic cyan", "#38BDF8", "#050A14", PostBase.DARK),
            TemplateLook("Optical amber", "#F59E0B", "#070910", PostBase.DARK),
            TemplateLook("Emerald lens", "#10B981", "#040E0A", PostBase.DARK),
            TemplateLook("Crimson loupe", "#F43F5E", "#0E0508", PostBase.DARK)
        ),
        layout = ::stDefineLayout
    ),

    stTemplate(
        id = "study-checklist",
        name = "Exam clipboard sheet",
        samples = mapOf(
            PostSlots.EYEBROW to "CHAPTER SUMMARY",
            PostSlots.HEADLINE to "Effects of climate on life",
            PostSlots.LIST to "Agriculture — crop type and harvest calendar\nVegetation — forest, savanna & alpine distribution\nSettlement — dense cool highlands vs arid lowlands\nWater resources — river volume, lakes & aquifers\nLivelihoods — highland farming vs lowland pastoralism"
        ),
        looks = listOf(
            TemplateLook("Sage Exam Pad", "#15803D", "#EFF7F1", PostBase.LIGHT),
            TemplateLook("Mint Revision", "#0D9488", "#ECFAF5", PostBase.LIGHT),
            TemplateLook("Forest Night", "#4ADE80", "#0C1A14", PostBase.DARK)
        ),
        build = ::stChecklistLayout
    ),

    stTemplate(
        id = "study-table",
        name = "Stitched kraft ledger",
        samples = mapOf(
            PostSlots.EYEBROW to "GEOGRAPHY • ETHIOPIA",
            PostSlots.HEADLINE to "Climatic zones",
            PostSlots.LIST to "|Zone|Altitude|Temp|Climate|\n|Wurch|Above 3,200 m|< 11.5°C|Alpine cold|\n|Dega|2,300–3,200 m|11.5–16°C|Cool highland|\n|Woina Dega|1,500–2,300 m|16–20°C|Temperate|\n|Kolla|500–1,500 m|20–27.5°C|Hot semi-arid|\n|Bereha|Below 500 m|> 27.5°C|Very hot arid|\n>> Key Point | Altitude decides the zone more than latitude does."
        ),
        looks = listOf(
            TemplateLook("Manila Ledger", "#1E40AF", "#F6EFE2", PostBase.LIGHT),
            TemplateLook("Sandstone Data", "#9A3412", "#F3E8D6", PostBase.LIGHT),
            TemplateLook("Espresso Ledger", "#F59E0B", "#181310", PostBase.DARK)
        ),
        build = ::stTableLayout
    ),

    stTemplate(
        id = "study-mnemonic",
        name = "Twin-ring mnemonic",
        samples = mapOf(
            PostSlots.EYEBROW to "MEMORY TRICK",
            PostSlots.NUMBER to "SQ3R",
            PostSlots.HEADLINE to "Five steps to study a chapter",
            PostSlots.LIST to "S — Survey headings, diagrams & summary first\nQ — Question what each section must answer\nR — Read actively looking for key concepts\nR — Recite main points aloud from memory\nR — Review notes after 24 hours & 7 days"
        ),
        looks = listOf(
            TemplateLook("Lavender Dot-Grid", "#7C3AED", "#F6F2FD", PostBase.LIGHT),
            TemplateLook("Rose Flip-Pad", "#DB2777", "#FDF2F8", PostBase.LIGHT),
            TemplateLook("Violet Night", "#C084FC", "#130F24", PostBase.DARK)
        ),
        build = ::stMnemonicLayout
    )
)

private fun stCoverLayout(size: PostSize): TemplateLayout {
    val slots = size.stPick(
        listOf(
            stText(PostSlots.EYEBROW, .055f, .08f, .92f, .045f, .030f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .055f, .14f, .92f, .18f, .090f, PostFont.DISPLAY, PostTone.BLUE),
            stText(PostSlots.BODY, .055f, .34f, .92f, .12f, .040f, PostFont.REGULAR, PostTone.DARK),
            stList(PostSlots.LIST, .055f, .48f, .92f, .36f, .038f, PostFont.REGULAR, PostTone.TEXT, ListStyle.DOT),
            stText(PostSlots.BUTTON, .055f, .86f, .92f, .06f, .032f, PostFont.BOLD, PostTone.RED)
        ),
        listOf(
            stText(PostSlots.EYEBROW, .055f, .08f, .92f, .035f, .027f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .055f, .13f, .92f, .16f, .100f, PostFont.DISPLAY, PostTone.BLUE),
            stText(PostSlots.BODY, .055f, .31f, .92f, .10f, .036f, PostFont.REGULAR, PostTone.TEXT),
            stList(PostSlots.LIST, .055f, .43f, .92f, .42f, .038f, PostFont.REGULAR, PostTone.TEXT, ListStyle.DOT),
            stText(PostSlots.BUTTON, .055f, .87f, .92f, .055f, .029f, PostFont.BOLD, PostTone.ACCENT)
        )
    )
    return stPaperLayout(size, slots)
}

private fun stListLayout(size: PostSize): TemplateLayout {
    val slots = size.stPick(
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .04f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .14f, .93f, .08f, .070f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .24f, .93f, .64f, .040f, PostFont.REGULAR, PostTone.TEXT, ListStyle.NUMBER)
        ),
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .03f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .13f, .93f, .08f, .074f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .23f, .93f, .66f, .041f, PostFont.REGULAR, PostTone.TEXT, ListStyle.NUMBER)
        )
    )
    return stPaperLayout(size, slots)
}

private fun stDefineLayout(size: PostSize): TemplateLayout = size.pick3(
    story = TemplateLayout(
        base = PostBase.DARK,
        backdrop = Backdrop.SPOT,
        logoAnchor = LogoAnchor.TOP_RIGHT,
        decor = listOf(
            DecorBox(DecorShape.FORENSIC_CALLOUT_SATELLITES, 0.05f, 0.09f, 0.90f, 0.56f, PostTone.ACCENT, panel = true),
            DecorBox(DecorShape.CARD, 0.06f, 0.67f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
            DecorBox(DecorShape.BAR, 0.06f, 0.67f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
        ),
        slots = listOf(
            SlotBox(PostSlots.WORD, 0.08f, 0.14f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.EYEBROW, 0.50f, 0.26f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.LIGHT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.BUTTON, 0.10f, 0.48f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.HEADLINE, 0.10f, 0.695f, 0.80f, 0.092f, size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
            SlotBox(PostSlots.BODY, 0.10f, 0.798f, 0.80f, 0.068f, size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f)
        )
    ),
    standard = TemplateLayout(
        base = PostBase.DARK,
        backdrop = Backdrop.SPOT,
        logoAnchor = LogoAnchor.TOP_RIGHT,
        decor = listOf(
            DecorBox(DecorShape.FORENSIC_CALLOUT_SATELLITES, 0.05f, 0.08f, 0.90f, 0.56f, PostTone.ACCENT, panel = true),
            DecorBox(DecorShape.CARD, 0.06f, 0.66f, 0.88f, 0.22f, PostTone.DEEP, alpha = 238, panel = true),
            DecorBox(DecorShape.BAR, 0.06f, 0.66f, 0.88f, 0.008f, PostTone.ACCENT, panel = true)
        ),
        slots = listOf(
            SlotBox(PostSlots.WORD, 0.08f, 0.14f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.EYEBROW, 0.50f, 0.26f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.LIGHT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.BUTTON, 0.10f, 0.48f, 0.40f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.HEADLINE, 0.10f, 0.685f, 0.80f, 0.095f, size = 56f, font = PostFont.DISPLAY, tone = PostTone.LIGHT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
            SlotBox(PostSlots.BODY, 0.10f, 0.790f, 0.80f, 0.070f, size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f)
        )
    ),
    wide = TemplateLayout(
        base = PostBase.DARK,
        backdrop = Backdrop.SPOT,
        logoAnchor = LogoAnchor.TOP_RIGHT,
        decor = listOf(
            DecorBox(DecorShape.FORENSIC_CALLOUT_SATELLITES, 0.04f, 0.09f, 0.49f, 0.80f, PostTone.ACCENT, panel = true),
            DecorBox(DecorShape.CARD, 0.55f, 0.15f, 0.40f, 0.70f, PostTone.DEEP, alpha = 238, panel = true),
            DecorBox(DecorShape.BAR, 0.55f, 0.15f, 0.40f, 0.009f, PostTone.ACCENT, panel = true)
        ),
        slots = listOf(
            SlotBox(PostSlots.WORD, 0.06f, 0.14f, 0.22f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.EYEBROW, 0.28f, 0.28f, 0.22f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.LIGHT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.BUTTON, 0.06f, 0.56f, 0.22f, 0.10f, size = 32f, font = PostFont.BOLD, tone = PostTone.ACCENT, caps = true, drawnByDecor = true),
            SlotBox(PostSlots.HEADLINE, 0.58f, 0.24f, 0.34f, 0.32f, size = 62f, font = PostFont.DISPLAY, tone = PostTone.LIGHT, caps = true, fit = FitMode.FILL, anchor = VAnchor.CENTER, leading = 0.96f),
            SlotBox(PostSlots.BODY, 0.58f, 0.60f, 0.34f, 0.18f, size = 30f, font = PostFont.REGULAR, tone = PostTone.LIGHT, fit = FitMode.FILL, anchor = VAnchor.TOP, leading = 1.15f)
        )
    )
)

private fun stChecklistLayout(size: PostSize): TemplateLayout {
    val slots = size.stPick(
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .04f, .027f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .14f, .93f, .14f, .074f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .30f, .93f, .58f, .038f, PostFont.BOLD, PostTone.TEXT, ListStyle.CHECK)
        ),
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .03f, .027f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .13f, .93f, .11f, .082f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .26f, .93f, .62f, .039f, PostFont.BOLD, PostTone.TEXT, ListStyle.CHECK)
        )
    )
    return stPaperLayout(size, slots)
}

private fun stTableLayout(size: PostSize): TemplateLayout {
    val slots = size.stPick(
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .04f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .14f, .93f, .08f, .072f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .24f, .93f, .64f, .034f, PostFont.REGULAR, PostTone.TEXT, ListStyle.ROW)
        ),
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .03f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.HEADLINE, .048f, .13f, .93f, .09f, .078f, PostFont.DISPLAY, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .24f, .93f, .64f, .035f, PostFont.REGULAR, PostTone.TEXT, ListStyle.ROW)
        )
    )
    return stPaperLayout(size, slots)
}

private fun stMnemonicLayout(size: PostSize): TemplateLayout {
    val slots = size.stPick(
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .04f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.NUMBER, .048f, .14f, .93f, .14f, .115f, PostFont.DISPLAY, PostTone.ACCENT),
            stText(PostSlots.HEADLINE, .048f, .30f, .93f, .10f, .055f, PostFont.BOLD, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .42f, .93f, .46f, .038f, PostFont.REGULAR, PostTone.TEXT, ListStyle.ROW)
        ),
        listOf(
            stText(PostSlots.EYEBROW, .048f, .08f, .93f, .03f, .026f, PostFont.BOLD, PostTone.RED, caps = true),
            stText(PostSlots.NUMBER, .048f, .13f, .93f, .10f, .120f, PostFont.DISPLAY, PostTone.ACCENT),
            stText(PostSlots.HEADLINE, .048f, .25f, .93f, .09f, .055f, PostFont.BOLD, PostTone.BLUE),
            stList(PostSlots.LIST, .048f, .36f, .93f, .52f, .039f, PostFont.REGULAR, PostTone.TEXT, ListStyle.ROW)
        )
    )
    return stPaperLayout(size, slots)
}
