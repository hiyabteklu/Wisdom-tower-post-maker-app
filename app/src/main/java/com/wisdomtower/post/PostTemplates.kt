package com.wisdomtower.post

import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class PostBase { DARK, LIGHT }

enum class PostTone {
    ACCENT,
    DEEP,
    GLOW,
    SECONDARY,
    LIGHT,
    DARK,
    TINT,
    SOFT,
    PAGE,
    TEXT,
    MUTED,
    PAPER,
    BLUE,
    RED
}

data class Backdrop(
    val from: PostTone,
    val to: PostTone,
    val angle: Float = 90f,
    val presetName: String = "Custom",
    val mid: PostTone? = null
) {
    val name: String get() = presetName

    companion object {
        val SPOT = Backdrop(PostTone.DEEP, PostTone.DARK, 135f, "Spot")
        val CORNER = Backdrop(PostTone.TINT, PostTone.DARK, 150f, "Corner")
        val RAYS = Backdrop(PostTone.GLOW, PostTone.DEEP, 120f, "Rays")
        val GRID = Backdrop(PostTone.SOFT, PostTone.DEEP, 90f, "Grid")
        val PAPER = Backdrop(PostTone.PAPER, PostTone.PAPER, 90f, "Paper")
        val MESH = Backdrop(PostTone.ACCENT, PostTone.DEEP, 140f, "Mesh")
        val DIAG = Backdrop(PostTone.ACCENT, PostTone.DARK, 135f, "Diag")
        val EDITORIAL = Backdrop(PostTone.DEEP, PostTone.SOFT, 160f, "Editorial")

        private val ALL = listOf(SPOT, CORNER, RAYS, GRID, PAPER, MESH, DIAG, EDITORIAL)
        fun values(): Array<Backdrop> = ALL.toTypedArray()
    }
}

enum class ScrimMode {
    NONE,
    TOP,
    BOTTOM,
    RIGHT,
    FULL
}

data class CutoutBox(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val rimTone: PostTone? = null,
    val shadow: Boolean = true
)

enum class PostFont {
    DISPLAY,
    BOLD,
    REGULAR,
    CONDENSED,
    SERIF,
    WIDE
}

/**
 * Must keep the exact 6 entries expected by PostStudyGrid.kt:860 exhaustive `when (style)`.
 */
enum class ListStyle {
    NONE,
    NUMBER,
    CHECK,
    DOT,
    LETTER,
    ROW
}

enum class DecorShape {
    CARD,
    BAR,
    LINE,
    QUOTE,
    PILL,
    BLOCK,
    CORNER,
    HALO,
    ARCH,
    SLANT,
    FRAME,
    PHONE,
    RECT,
    ROUND,
    DISC,
    GLOW,
    RING,
    WAVE,
    DOTS,
    STRIPES,
    GEM,
    DIAMOND,
    TRIANGLE,
    HEXAGON,
    DEVICE_3D,
    DOC_STACK,
    PEEL_CORNER,
    TAPE_BAND,
    RIBBON_PATH,
    CARD_FAN,
    MONUMENT_SLAB,
    SPOTLIGHT_CONE,
    PORTAL_ARCH,
    STARBURST,
    SPEECH_STAGE,
    CHECK_CARDS,
    DATE_SLAB,
    FLOATING_OBJECT,
    SCENE_ESCKEY,
    SCENE_BOOKPOOL,
    SCENE_HOUSEDOOR,
    SCENE_DESKFLAT,
    SCENE_FACELIGHT,
    SCENE_PENCILCITY,
    SCENE_BACKPACKPORTAL,
    SCENE_CLOCKHANG,
    SCENE_EXAMCLIFF,
    SCENE_CAPUFO,
    SCENE_PAPERBOAT,
    SUSPENDED_MOBILES,
    RISING_MIST,
    LAPTOP_16_9,
    PORTAL_FRAME_BREAKER,
    PRISM_GLASS_STRIPS,
    ORBITAL_HALO,
    OBSIDIAN_MIRROR_STAGE,
    KINETIC_RIBBON_WEAVE,
    DUOTONE_GEL_BEAM,
    TYPOGRAPHIC_PLINTH,
    DARKROOM_APERTURE,
    TORN_ZINE_COLLAGE,
    ARCHITECTURAL_BLUEPRINT,
    PERSPECTIVE_RUNWAY,
    KINETIC_SLICED_LOUVERS,
    CONTACT_SHEET_FILM,
    ECLIPSE_HALO_STAGE,
    ANAMORPHIC_ROOM_CORNER,
    SPLIT_XRAY_LOUPE,
    LIQUID_CHROME_SWISS,
    ISOMETRIC_MUSEUM_PLINTHS,
    ANALOG_CONTACT_WAX,
    OFFSET_SLICE_SHUTTER,
    CHIAROSCURO_RIM_REVEAL,
    CHROMATIC_LENTICULAR_LOUVERS,
    BRUTALIST_RISO_ZINE,
    CENSORED_REDACTION_UV,
    ACCORDION_VINYL_STACK,
    HOLOGRAPHIC_VIP_PASS,
    ISOMETRIC_SPIRAL_MONOGRAPH,
    SPATIAL_GLASS_ORBIT,
    SOLARI_SPLIT_FLAP_BOARD,
    COLLECTOR_SLIPCASE_FOIL,
    KNOCKOUT_PORTRAIT_TYPE,
    TYPOGRAPHIC_FLOOR_SHADOW,
    TYPOGRAPHIC_TWIN_SHADOW,
    STROBE_ECHO_TRAIL,
    ACCORDION_PLEAT_FOLD,
    CYBERNETIC_SPLIT_MASK,
    INFINITE_WORD_CORRIDOR,
    ZERO_GRAVITY_GLASS_SHARDS,
    THERMAL_REALITY_STRIP,
    ALTERNATING_STRIP_WEAVE,
    FLASHLIGHT_TEXT_CONE,
    ASPHALT_PERSPECTIVE_CROSSWALK,
    SONIC_BOOM_SHOCKWAVE,
    FORENSIC_CALLOUT_SATELLITES,
    CONTOUR_BENDING_WAVE_WORDS
}

enum class DecorLayer {
    BEHIND_PHOTO,
    FRONT_OF_PHOTO
}

data class DecorBox(
    val shape: DecorShape,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val tone: PostTone,
    val alpha: Int = 255,
    val frameBack: Int = 0,
    val panel: Boolean = false,
    val rotate: Float = 0f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val variant: Int = 0,
    val secondaryTone: PostTone? = null,
    val layer: DecorLayer = DecorLayer.BEHIND_PHOTO
)

class SlotBox(
    val slot: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    size: Float,
    val font: PostFont,
    val tone: PostTone,
    val centered: Boolean = false,
    val caps: Boolean = false,
    val list: ListStyle = ListStyle.NONE,
    val literal: String? = null,
    val fit: FitMode = FitMode.LEGACY,
    val anchor: VAnchor = VAnchor.TOP,
    val rotate: Float = 0f,
    val tracking: Float = 0f,
    val leading: Float = 1.08f,
    val fx: TextFx = TextFx.SOLID,
    val fxTo: PostTone = PostTone.ACCENT,
    val chip: PostTone? = null,
    val dimOthers: Float = 1f,
    val shadow: TextShadow? = null,
    val maxLines: Int = 0,
    val stackFx: List<TextFx> = emptyList(),
    val anchorsFrom: DecorShape? = null,
    val drawnByDecor: Boolean = false,
    val perspectiveQuad: FloatArray? = null
) {
    /**
     * Normalized fraction of min(width, height).
     * When the size passed in is > 2f (given in 1080p pixels), converts to a fraction and enforces PostDesignRules minimums.
     */
    val size: Float = if (size > 2.0f) {
        val frac = size / 1080f
        when (slot) {
            PostSlots.HEADLINE -> maxOf(frac, 0.053f)
            PostSlots.BODY, PostSlots.LIST -> maxOf(frac, 0.032f)
            PostSlots.EYEBROW, PostSlots.BUTTON -> maxOf(frac, 0.025f)
            else -> frac
        }
    } else {
        size
    }

    constructor(
        slot: String,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        size: Float,
        font: PostFont,
        tone: PostTone,
        centered: Boolean = false,
        caps: Boolean = false,
        list: ListStyle = ListStyle.NONE,
        literal: Boolean,
        fit: FitMode = FitMode.LEGACY,
        anchor: VAnchor = VAnchor.TOP,
        rotate: Float = 0f,
        tracking: Float = 0f,
        leading: Float = 1.08f,
        fx: TextFx = TextFx.SOLID,
        fxTo: PostTone = PostTone.ACCENT,
        chip: PostTone? = null,
        dimOthers: Float = 1f,
        shadow: TextShadow? = null,
        maxLines: Int = 0,
        stackFx: List<TextFx> = emptyList(),
        anchorsFrom: DecorShape? = null,
        drawnByDecor: Boolean = false,
        perspectiveQuad: FloatArray? = null
    ) : this(
        slot = slot,
        x = x,
        y = y,
        w = w,
        h = h,
        size = size,
        font = font,
        tone = tone,
        centered = centered,
        caps = caps,
        list = list,
        literal = if (literal) slot else null,
        fit = fit,
        anchor = anchor,
        rotate = rotate,
        tracking = tracking,
        leading = leading,
        fx = fx,
        fxTo = fxTo,
        chip = chip,
        dimOthers = dimOthers,
        shadow = shadow,
        maxLines = maxLines,
        stackFx = stackFx,
        anchorsFrom = anchorsFrom,
        drawnByDecor = drawnByDecor,
        perspectiveQuad = perspectiveQuad
    )
}

data class PhotoCell(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val panOffsetX: Float = 0f,
    val panOffsetY: Float = 0f,
    val rotate: Float = 0f,
    val radius: Float = 0.028f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val photoIndex: Int = 0,
    val rimTone: PostTone? = null,
    val shadow: Boolean = false
)

data class PostPhotoArea(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val circle: Boolean = false,
    val rounded: Boolean = false,
    val fadeBottom: Boolean = false,
    val fadeTop: Boolean = false,
    val fadeRight: Boolean = false,
    val cells: List<PhotoCell> = emptyList(),
    val rotate: Float = 0f,
    val dim: Int = 0,
    val arch: Boolean = false,
    val corner: Float = 0f,
    val scrim: ScrimMode = ScrimMode.NONE,
    val rimTone: PostTone? = null,
    val shadow: Boolean = false,
    val innerShadow: Boolean = false,
    val lightSpill: Boolean = false,
    val clipShape: ((RectF) -> android.graphics.Path)? = null
) {
    val mask: PhotoFrame?
        get() = when {
            arch -> PhotoFrame.ARCH
            circle -> PhotoFrame.CIRCLE
            rounded || corner > 0f -> PhotoFrame.ROUNDED
            else -> null
        }
}

data class SocialArea(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val darkCards: Boolean = true
)

data class TemplateLayout(
    val base: PostBase = PostBase.DARK,
    val decor: List<DecorBox> = emptyList(),
    val slots: List<SlotBox> = emptyList(),
    val photo: PostPhotoArea? = null,
    val footerLight: Boolean = true,
    val backdrop: Backdrop? = null,
    val clean: Boolean = false,
    val bare: Boolean = false,
    val social: SocialArea? = null,
    val bleed: Boolean = false,
    val logoAnchor: LogoAnchor = LogoAnchor.TOP_LEFT,
    val logoKeepOut: RectF? = null,
    val cutoutShowDefault: Boolean = false,
    val cutoutStyle: CutoutStyle = CutoutStyle.RIM_GLOW,
    val cutout: Any? = null,
    val safeFit: Boolean = true
)

data class TemplateLook(
    val name: String = "Default",
    val accentHex: String? = null,
    val bgHex: String? = null,
    val base: PostBase? = null,
    val backdrop: Backdrop? = null,
    val mesh: MeshStyle = MeshStyle.OFF,
    val grain: Boolean = false,
    val frame: PhotoFrame? = null,
    val frameBorder: Boolean = false,
    val textBehind: Set<String> = emptySet(),
    val cutoutX: Float = 0.5f,
    val cutoutY: Float = 0.94f,
    val cutoutScale: Float = 1f,
    val cutoutStyle: CutoutStyle? = null
) {
    constructor(
        name: String,
        accentHex: String?,
        bgHex: String?,
        base: PostBase?,
        cutoutStyle: CutoutStyle
    ) : this(
        name = name,
        accentHex = accentHex,
        bgHex = bgHex,
        base = base,
        backdrop = null,
        cutoutStyle = cutoutStyle
    )
}

class PostTemplateSpec(
    val id: String,
    val name: String,
    val family: String,
    val samples: Map<String, String>,
    val look: TemplateLook? = null,
    val looks: List<TemplateLook> = if (look != null) listOf(look) else emptyList(),
    val slots: List<String> = samples.keys.toList(),
    val layout: (PostSize) -> TemplateLayout
) {
    val sample: Map<String, String> get() = samples

    val photoSlotCount: Int
        get() = listOf(PostSize.LANDSCAPE, PostSize.STORY, PostSize.WIDE).maxOf { size ->
            val l = layout(size)
            val areaCount = l.photo?.let { area ->
                if (area.cells.isEmpty()) 1
                else maxOf(area.cells.size, (area.cells.maxOfOrNull { it.photoIndex } ?: 0) + 1)
            } ?: 0
            val device3DCount = l.decor
                .filter { it.shape == DecorShape.DEVICE_3D }
                .maxOfOrNull { d ->
                    when (d.variant) {
                        0 -> 1
                        1, 3, 6, 12, 13, 14, 17, 18, 19, 20, 21, 22, 23, 25, 27, 28, 30, 31 -> 2
                        2, 11, 15, 16, 26, 29, 33 -> 3
                        4, 5, 7, 8, 9, 10, 24, 32 -> 4
                        else -> 1
                    }
                } ?: 0
            val editorialPhotoCount = when {
                l.decor.any {
                    it.shape == DecorShape.CONTACT_SHEET_FILM ||
                        it.shape == DecorShape.ANALOG_CONTACT_WAX ||
                        it.shape == DecorShape.ACCORDION_VINYL_STACK ||
                        it.shape == DecorShape.COLLECTOR_SLIPCASE_FOIL
                } -> 3
                l.decor.any {
                    it.shape == DecorShape.SPLIT_XRAY_LOUPE ||
                        it.shape == DecorShape.HOLOGRAPHIC_VIP_PASS
                } -> 2
                l.decor.any {
                    it.shape == DecorShape.PHONE ||
                        it.shape == DecorShape.LAPTOP_16_9 ||
                        it.shape == DecorShape.KINETIC_SLICED_LOUVERS ||
                        it.shape == DecorShape.ANAMORPHIC_ROOM_CORNER ||
                        it.shape == DecorShape.LIQUID_CHROME_SWISS ||
                        it.shape == DecorShape.ISOMETRIC_MUSEUM_PLINTHS ||
                        it.shape == DecorShape.OFFSET_SLICE_SHUTTER ||
                        it.shape == DecorShape.CHIAROSCURO_RIM_REVEAL ||
                        it.shape == DecorShape.CHROMATIC_LENTICULAR_LOUVERS ||
                        it.shape == DecorShape.BRUTALIST_RISO_ZINE ||
                        it.shape == DecorShape.ISOMETRIC_SPIRAL_MONOGRAPH ||
                        it.shape == DecorShape.KNOCKOUT_PORTRAIT_TYPE ||
                        it.shape == DecorShape.TYPOGRAPHIC_FLOOR_SHADOW ||
                        it.shape == DecorShape.TYPOGRAPHIC_TWIN_SHADOW ||
                        it.shape == DecorShape.STROBE_ECHO_TRAIL ||
                        it.shape == DecorShape.ACCORDION_PLEAT_FOLD ||
                        it.shape == DecorShape.CYBERNETIC_SPLIT_MASK ||
                        it.shape == DecorShape.INFINITE_WORD_CORRIDOR ||
                        it.shape == DecorShape.ZERO_GRAVITY_GLASS_SHARDS ||
                        it.shape == DecorShape.THERMAL_REALITY_STRIP ||
                        it.shape == DecorShape.ALTERNATING_STRIP_WEAVE ||
                        it.shape == DecorShape.FLASHLIGHT_TEXT_CONE ||
                        it.shape == DecorShape.ASPHALT_PERSPECTIVE_CROSSWALK ||
                        it.shape == DecorShape.SONIC_BOOM_SHOCKWAVE ||
                        it.shape == DecorShape.FORENSIC_CALLOUT_SATELLITES ||
                        it.shape == DecorShape.CONTOUR_BENDING_WAVE_WORDS
                } -> 1
                else -> 0
            }
            maxOf(areaCount, device3DCount, editorialPhotoCount)
        }

    val usesPhoto: Boolean
        get() = photoSlotCount > 0

    constructor(
        id: String,
        name: String,
        family: String,
        slots: List<String>,
        sample: Map<String, String>,
        looks: List<TemplateLook> = emptyList(),
        layout: (PostSize) -> TemplateLayout
    ) : this(
        id = id,
        name = name,
        family = family,
        samples = sample,
        look = looks.firstOrNull(),
        looks = looks,
        slots = slots,
        layout = layout
    )
}

fun rotBox(w: Float, h: Float, deg: Float): Pair<Float, Float> {
    val rad = Math.toRadians(abs(deg).toDouble())
    val c = cos(rad).toFloat()
    val s = sin(rad).toFloat()
    return (w * c + h * s) to (w * s + h * c)
}

fun PostDoc.withLook(look: TemplateLook): PostDoc = copy(
    accentHex = look.accentHex ?: accentHex,
    backgroundHex = look.bgHex ?: backgroundHex,
    bgMode = BgMode.TEMPLATE,
    manualAccent = false,
    meshStyle = if (look.mesh != MeshStyle.OFF) look.mesh else meshStyle,
    grain = look.grain || grain,
    photoFrame = look.frame ?: photoFrame,
    frameBorder = look.frameBorder || frameBorder,
    textBehind = if (look.textBehind.isNotEmpty()) look.textBehind else textBehind,
    cutoutStyle = look.cutoutStyle ?: cutoutStyle
)

fun PostDoc.withTemplate(spec: PostTemplateSpec): PostDoc {
    val mergedTexts = PostSlots.withDerivedSlots(spec.samples + texts, spec.slots)
    val base = copy(
        templateId = spec.id,
        lookIndex = 0,
        bgMode = BgMode.TEMPLATE,
        manualAccent = false,
        texts = mergedTexts
    )
    return spec.look?.let { base.withLook(it) } ?: base
}

fun PostTemplateSpec.withLookIndex(index: Int): PostTemplateSpec {
    if (looks.isEmpty()) return this
    val chosen = looks[index.coerceIn(0, looks.lastIndex)]
    return PostTemplateSpec(
        id = id,
        name = name,
        family = family,
        samples = samples,
        look = chosen,
        looks = looks,
        slots = slots
    ) { size ->
        val raw = layout(size)
        raw.copy(
            base = chosen.base ?: raw.base,
            backdrop = chosen.backdrop ?: raw.backdrop
        )
    }
}

/**
 * Legacy template ID mapping (Section 6 of docs/TEMPLATE_REDESIGN_PLAN.md + Section 8 of docs/SHOWCASE_TEMPLATES_PLAN.md).
 * Old drafts and inbox batches saved under any removed template ID resolve cleanly to their new showcase replacement.
 */
val LegacyTemplateIds: Map<String, String> = mapOf(
    // First-generation legacy IDs -> current showcase IDs
    "bold-quote" to "info-pullquote",
    "bold-stat" to "info-stat",
    "bold-tip" to "info-bignumber",
    "bold-words" to "type-spotlightcut",
    "bold-minimal" to "type-auroraword",
    "bold-ribbon" to "ltr-bigword",
    "bold-versus" to "info-strikereveal",
    "bold-callout" to "mkt-alerttape",
    "bold-steps" to "info-bignumber",
    "bold-banner" to "type-ink",

    "split-left" to "ltr-mirrorsplit",
    "split-top" to "ltr-number",
    "split-corner" to "type-grid",
    "split-diagonal" to "ltr-bigword",
    "split-band" to "type-chips",
    "split-pillar" to "ltr-coverline",
    "split-card" to "info-definition",
    "split-frame" to "mkt-poster",
    "split-step" to "info-twinphones",
    "split-arch" to "ltr-portal",

    "photo-full" to "photo-floor",
    "photo-circle" to "photo-voiceframe",
    "photo-card" to "photo-polaroid",
    "photo-left" to "photo-cornerpeel",
    "photo-top" to "photo-cover",
    "photo-badge" to "photo-gueststage",
    "photo-frame" to "photo-cover",
    "photo-strip" to "photo-triptych",
    "photo-arch" to "photo-behind",
    "photo-quote" to "photo-voiceframe",
    "photo-corner" to "photo-cornerpeel",
    "photo-split" to "photo-triptych",
    "photo-spotlight" to "photo-behind",
    "photo-banner" to "photo-floor",

    "info-list" to "info-bignumber",
    "info-compare" to "info-strikereveal",
    "info-fact" to "info-stat",
    "info-glossary" to "info-definition",
    "info-rule" to "info-formula",
    "info-summary" to "info-definition",

    "mkt-announce" to "mkt-poster",
    "mkt-event" to "mkt-ticket",
    "mkt-offer" to "mkt-poster",
    "mkt-cta" to "mkt-docstack",
    "mkt-quote" to "info-pullquote",
    "mkt-stat" to "mkt-monument",
    "mkt-launch" to "mkt-poster",
    "mkt-alert" to "mkt-alerttape",
    "mkt-card" to "mkt-docstack",
    "social-follow" to "mkt-follow",

    // Second-generation 20 replaced IDs -> new showcase IDs (SHOWCASE_TEMPLATES_PLAN.md Section 8)
    "ltr-window" to "ltr-portal",
    "ltr-dropcap" to "ltr-coverline",
    "ltr-split" to "ltr-mirrorsplit",
    "type-aurora" to "type-auroraword",
    "type-spotlight" to "type-spotlightcut",
    "photo-idcard" to "photo-gueststage",
    "photo-testimonial" to "photo-voiceframe",
    "photo-tag" to "photo-cornerpeel",
    "info-quote" to "info-pullquote",
    "info-versus" to "info-strikereveal",
    "info-tip" to "info-bignumber",
    "info-checklist" to "info-triplestack",
    "info-quiz" to "info-questionhero",
    "info-qa" to "info-twinphones",
    "info-flashcard" to "info-cardfan",
    "info-timeline" to "info-ribbonpath",
    "info-timetable" to "info-dateslab",
    "mkt-milestone" to "mkt-monument",
    "mkt-notice" to "mkt-alerttape",
    "mkt-download" to "mkt-docstack"
)

val PostTemplates: List<PostTemplateSpec> by lazy {
    LetterTemplates +
        TypeTemplates +
        PhotoTemplates +
        InfoTemplates +
        MarketingTemplates +
        StudyTemplates +
        DeviceTemplates +
        SceneTemplates
}

fun postTemplate(id: String): PostTemplateSpec {
    var mappedId = id
    var hops = 0
    while (LegacyTemplateIds.containsKey(mappedId) && hops < 4) {
        mappedId = LegacyTemplateIds[mappedId] ?: break
        hops++
    }
    return PostTemplates.firstOrNull { it.id == mappedId }
        ?: PostTemplates.firstOrNull { it.id == id }
        ?: PostTemplates.first()
}
