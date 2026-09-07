package com.halalify.kotlin.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.BitmapFactory
import android.provider.OpenableColumns
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.roundToInt
import com.halalify.kotlin.R
import com.halalify.kotlin.capture.CaptureUiState
import com.halalify.kotlin.settings.AppLanguage
import com.halalify.kotlin.settings.AppThemeMode
import com.halalify.kotlin.settings.BlurSettings
import com.halalify.kotlin.settings.BlurStyle
import com.halalify.kotlin.settings.BlurTarget
import com.halalify.kotlin.settings.MIN_BLUR_INTENSITY
import com.halalify.kotlin.settings.normalizeBlurIntensity
import com.halalify.kotlin.ui.theme.HalalifyTheme
import com.halalify.kotlin.ui.theme.HeroHeadline
import com.halalify.kotlin.ui.theme.LocalNeuShadow
import com.halalify.kotlin.ui.theme.glow
import com.halalify.kotlin.ui.theme.neuInset
import com.halalify.kotlin.ui.theme.neuRaised
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.luminance

private val StopRed = Color(0xFFC62828)
private const val MUSIC_ISOLATION_AVAILABLE = false

private fun charArrayOf(vararg codePoints: Int): CharArray =
    codePoints.map { it.toChar() }.toCharArray()

private val PAYPAL_SUPPORT_URL = String(charArrayOf(0x68, 0x74, 0x74, 0x70, 0x73, 0x3a, 0x2f, 0x2f, 0x77, 0x77, 0x77, 0x2e, 0x70, 0x61, 0x79, 0x70, 0x61, 0x6c, 0x2e, 0x63, 0x6f, 0x6d, 0x2f, 0x70, 0x61, 0x79, 0x70, 0x61, 0x6c, 0x6d, 0x65, 0x2f, 0x48, 0x61, 0x6c, 0x61, 0x6c, 0x6c, 0x69, 0x66, 0x79))
private val BUY_ME_A_COFFEE_SUPPORT_URL = String(charArrayOf(0x68, 0x74, 0x74, 0x70, 0x73, 0x3a, 0x2f, 0x2f, 0x62, 0x75, 0x79, 0x6d, 0x65, 0x61, 0x63, 0x6f, 0x66, 0x66, 0x65, 0x2e, 0x63, 0x6f, 0x6d, 0x2f, 0x68, 0x61, 0x6c, 0x61, 0x6c, 0x69, 0x66, 0x79))

private val AppBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background
private val AppSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface
private val AppSurfaceHigh: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant
private val Accent: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val AccentSoft: Color
    @Composable get() = MaterialTheme.colorScheme.primaryContainer
private val TextPrimary: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val TextSecondary: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val Outline: Color
    @Composable get() = MaterialTheme.colorScheme.outline

/** Card surface — one step above the page background for a sense of layering. */
private val AppCard: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceContainerLow
/** Raised inner elements (icon chips, previews) — one step above a card. */
private val AppCardRaised: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh

private data class UiStrings(
    val quickControls: String,
    val protectionProfile: String,
    val quickControlsDescription: String,
    val settings: String,
    val settingsTitle: String,
    val settingsDescription: String,
    val monitoring: String,
    val monitoringDescription: String,
    val images: String,
    val imagesDescription: String,
    val video: String,
    val videoDescription: String,
    val musicIsolation: String,
    val musicIsolationDescription: String,
    val comingSoon: String,
    val websiteProtection: String,
    val websiteProtectionDescription: String,
    val active: String,
    val automatic: String,
    val appearance: String,
    val appearanceDescription: String,
    val colorMode: String,
    val edit: String,
    val done: String,
    val language: String,
    val languageDescription: String,
    val support: String,
    val supportDescription: String,
    val paypal: String,
    val buyMeACoffee: String,
    val openSupportLink: String,
    val back: String,
    val openSettings: String,
    val on: String,
    val off: String,
    val heroOn: String,
    val heroOff: String,
    val heroOnHint: String,
    val heroOffHint: String,
    val musicCardTitle: String,
    val musicCardDescription: String,
    val ready: String,
    val mediaUrlPlaceholder: String,
    val chooseFile: String,
    val noFile: String,
    val createSpeechCopy: String,
    val addSource: String,
    val blurStrength: String,
    val denseProtection: String,
    val lightProtection: String,
    val balancedProtection: String,
    val levelLabel: (Int) -> String,
    val levelOne: String,
    val levelFive: String,
    val protectedScreen: String,
    val protectedScreenDescription: String,
    val privateTitle: String,
    val privateDescription: String,
    val firstRunTitle: String,
    val firstRunDescription: String,
    val firstRunStepProfile: String,
    val firstRunStepPermissions: String,
    val firstRunStepStart: String,
    val firstRunOpenSettings: String,
    val firstRunContinue: String,
    val firstRunNotNow: String,
    val accessibilityGuideTitle: String,
    val accessibilityGuideDescription: String,
    val accessibilityGuideStepOpen: String,
    val accessibilityGuideStepEnable: String,
    val accessibilityGuideStepReturn: String,
    val accessibilityGuideOpenSystem: String,
    val accessibilityGuideNotNow: String,
    val accessibilityGuideSettingsTitle: String,
    val accessibilityGuideDownloadedApps: String,
    val accessibilityGuideOff: String,
    val accessibilityGuideTapHint: String,
)

private val EnglishUi = UiStrings(
    support = String(charArrayOf(0x53, 0x75, 0x70, 0x70, 0x6f, 0x72, 0x74, 0x20, 0x48, 0x61, 0x6c, 0x61, 0x6c, 0x69, 0x66, 0x79)),
    supportDescription = String(charArrayOf(0x48, 0x65, 0x6c, 0x70, 0x20, 0x6b, 0x65, 0x65, 0x70, 0x20, 0x70, 0x72, 0x69, 0x76, 0x61, 0x63, 0x79, 0x20, 0x70, 0x72, 0x6f, 0x74, 0x65, 0x63, 0x74, 0x69, 0x6f, 0x6e, 0x20, 0x66, 0x72, 0x65, 0x65, 0x20, 0x61, 0x6e, 0x64, 0x20, 0x69, 0x6d, 0x70, 0x72, 0x6f, 0x76, 0x69, 0x6e, 0x67, 0x2e)),
    paypal = String(charArrayOf(0x50, 0x61, 0x79, 0x50, 0x61, 0x6c)),
    buyMeACoffee = String(charArrayOf(0x42, 0x75, 0x79, 0x20, 0x6d, 0x65, 0x20, 0x61, 0x20, 0x63, 0x6f, 0x66, 0x66, 0x65, 0x65)),
    openSupportLink = String(charArrayOf(0x4f, 0x70, 0x65, 0x6e)),
    quickControls = "QUICK CONTROLS",
    protectionProfile = "Protection profile",
    quickControlsDescription = "Choose who to blur and adjust the protection effect.",
    settings = "SETTINGS",
    settingsTitle = "Everything in one place",
    settingsDescription = "Manage monitoring, audio isolation and the app appearance.",
    monitoring = "Monitoring",
    monitoringDescription = "Choose which content Halalify protects locally.",
    images = "Images",
    imagesDescription = "Protect detections in still images.",
    video = "Video",
    videoDescription = "Protect detections in changing frames.",
    musicIsolation = "Music isolation",
    musicIsolationDescription = "Mute detected music during protected playback.",
    comingSoon = "Coming soon",
    websiteProtection = "Website protection",
    websiteProtectionDescription = "Optional website filtering. Turn it on when you need it.",
    active = "Active",
    automatic = "Automatic",
    appearance = "Appearance",
    appearanceDescription = "Change the app theme. Blur controls stay on the home screen for quick access.",
    colorMode = "Color mode",
    edit = "Edit",
    done = "Done",
    language = "Language",
    languageDescription = "Choose the language used throughout Halalify.",
    back = "Back",
    openSettings = "Open settings",
    on = "ON",
    off = "OFF",
    heroOn = "Protection active",
    heroOff = "Protection is off",
    heroOnHint = "Halalify is filtering this screen on your device.",
    heroOffHint = "Tap the power button to start protecting your screen.",
    musicCardTitle = "Remove music from a file",
    musicCardDescription = "Choose a media file or direct MP4/M4A link to create a speech-focused copy.",
    ready = "Ready",
    mediaUrlPlaceholder = "https://example.com/video.mp4 or audio.m4a",
    chooseFile = "Choose file",
    noFile = "No file selected",
    createSpeechCopy = "Create speech-only copy",
    addSource = "Add source to start",
    blurStrength = "Blur strength",
    denseProtection = "Dense protection",
    lightProtection = "Light protection",
    balancedProtection = "Balanced protection",
    levelLabel = { level -> "Level $level/5" },
    levelOne = "Level 1",
    levelFive = "Level 5",
    protectedScreen = "Protected screen",
    protectedScreenDescription = "A private preview of the same protection drawn over the shared screen.",
    privateTitle = "Your screen stays private",
    privateDescription = "Detection runs on your device. Preview frames are never saved or uploaded.",
    firstRunTitle = "Set up protection",
    firstRunDescription = "Before the first start, follow these quick steps to let Halalify protect your screen.",
    firstRunStepProfile = "Choose who to blur and adjust the blur style on the home screen.",
    firstRunStepPermissions = "Allow screen capture and enable the Halalify private overlay when Android asks.",
    firstRunStepStart = "Return to Halalify and press the power button again to start protection.",
    firstRunOpenSettings = "Open settings",
    firstRunContinue = "Continue",
    firstRunNotNow = "Not now",
    accessibilityGuideTitle = "Enable the private blur overlay",
    accessibilityGuideDescription = "Android needs one accessibility permission so Halalify can draw the protected layer above other apps.",
    accessibilityGuideStepOpen = "In the next screen, tap Halalify private blur overlay under Downloaded apps.",
    accessibilityGuideStepEnable = "Turn on the switch, confirm the Android dialog, then return to Halalify.",
    accessibilityGuideStepReturn = "After you come back, the screen-sharing permission will appear automatically.",
    accessibilityGuideOpenSystem = "Open Accessibility",
    accessibilityGuideNotNow = "Not now",
    accessibilityGuideSettingsTitle = "Accessibility",
    accessibilityGuideDownloadedApps = "Downloaded apps",
    accessibilityGuideOff = "Off",
    accessibilityGuideTapHint = "Tap this item",
)

private val ArabicUi = UiStrings(
    support = String(charArrayOf(0x62f, 0x639, 0x645, 0x20, 0x48, 0x61, 0x6c, 0x61, 0x6c, 0x69, 0x66, 0x79)),
    supportDescription = String(charArrayOf(0x633, 0x627, 0x647, 0x645, 0x20, 0x641, 0x64a, 0x20, 0x627, 0x633, 0x62a, 0x645, 0x631, 0x627, 0x631, 0x20, 0x62a, 0x637, 0x648, 0x64a, 0x631, 0x20, 0x62d, 0x645, 0x627, 0x64a, 0x629, 0x20, 0x627, 0x644, 0x62e, 0x635, 0x648, 0x635, 0x64a, 0x629, 0x2e)),
    paypal = String(charArrayOf(0x627, 0x644, 0x62f, 0x639, 0x645, 0x20, 0x639, 0x628, 0x631, 0x20, 0x50, 0x61, 0x79, 0x50, 0x61, 0x6c)),
    buyMeACoffee = String(charArrayOf(0x627, 0x634, 0x62a, 0x631, 0x650, 0x20, 0x644, 0x64a, 0x20, 0x642, 0x647, 0x648, 0x629)),
    openSupportLink = String(charArrayOf(0x641, 0x62a, 0x62d)),
    quickControls = "تحكم سريع",
    protectionProfile = "ملف الحماية",
    quickControlsDescription = "اختر الفئة التي تريد حجبها واضبط تأثير الحجب.",
    settings = "الإعدادات",
    settingsTitle = "كل الخيارات في مكان واحد",
    settingsDescription = "تحكم بالمراقبة وعزل الصوت ومظهر التطبيق.",
    monitoring = "المراقبة",
    monitoringDescription = "اختر المحتوى الذي يحميه Halalify على جهازك.",
    images = "الصور",
    imagesDescription = "حماية العناصر المكتشفة في الصور الثابتة.",
    video = "الفيديو",
    videoDescription = "حماية العناصر المكتشفة في الإطارات المتحركة.",
    musicIsolation = "عزل الموسيقى",
    musicIsolationDescription = "كتم الموسيقى المكتشفة أثناء التشغيل المحمي.",
    comingSoon = "سيتوفر قريبًا",
    websiteProtection = "حماية المواقع",
    websiteProtectionDescription = "حماية اختيارية للمواقع. فعّلها عند الحاجة.",
    active = "نشطة",
    automatic = "تلقائية",
    appearance = "المظهر",
    appearanceDescription = "غيّر مظهر التطبيق. تبقى خيارات البلور في الصفحة الرئيسية للوصول السريع.",
    colorMode = "نمط الألوان",
    edit = "تعديل",
    done = "تم",
    language = "اللغة",
    languageDescription = "اختر اللغة المستخدمة في Halalify.",
    back = "رجوع",
    openSettings = "فتح الإعدادات",
    on = "تشغيل",
    off = "إيقاف",
    heroOn = "الحماية مفعّلة",
    heroOff = "الحماية متوقفة",
    heroOnHint = "يقوم Halalify بتصفية هذه الشاشة على جهازك.",
    heroOffHint = "اضغط زر التشغيل لبدء حماية شاشتك.",
    musicCardTitle = "إزالة الموسيقى من ملف",
    musicCardDescription = "اختر ملفًا أو رابط MP4/M4A مباشرًا لإنشاء نسخة تركز على الكلام.",
    ready = "جاهز",
    mediaUrlPlaceholder = "رابط مباشر مثل video.mp4 أو audio.m4a",
    chooseFile = "اختيار ملف",
    noFile = "لم يتم اختيار ملف",
    createSpeechCopy = "إنشاء نسخة بدون موسيقى",
    addSource = "أضف مصدرًا للبدء",
    blurStrength = "قوة البلور",
    denseProtection = "حماية قوية",
    lightProtection = "حماية خفيفة",
    balancedProtection = "حماية متوازنة",
    levelLabel = { level -> "المستوى $level/5" },
    levelOne = "المستوى 1",
    levelFive = "المستوى 5",
    protectedScreen = "الشاشة المحمية",
    protectedScreenDescription = "معاينة خاصة لنفس الحماية المطبقة على الشاشة المشتركة.",
    privateTitle = "شاشتك تبقى خاصة",
    privateDescription = "تعمل المعالجة على جهازك، ولا يتم حفظ إطارات المعاينة أو رفعها.",
    firstRunTitle = "إعداد الحماية",
    firstRunDescription = "قبل التشغيل الأول، اتبع هذه الخطوات السريعة للسماح لـ Halalify بحماية شاشتك.",
    firstRunStepProfile = "اختر الفئة التي تريد حجبها واضبط نوع البلور من الصفحة الرئيسية.",
    firstRunStepPermissions = "اسمح بمشاركة الشاشة وفعّل طبقة Halalify الخاصة عندما يطلب Android ذلك.",
    firstRunStepStart = "ارجع إلى Halalify واضغط زر التشغيل مرة أخرى لبدء الحماية.",
    firstRunOpenSettings = "فتح الإعدادات",
    firstRunContinue = "متابعة",
    firstRunNotNow = "ليس الآن",
    accessibilityGuideTitle = "فعّل طبقة البلور الخاصة",
    accessibilityGuideDescription = "يحتاج Android إلى صلاحية إمكانية وصول حتى يتمكن Halalify من رسم طبقة الحماية فوق التطبيقات الأخرى.",
    accessibilityGuideStepOpen = "في الشاشة التالية، اضغط على Halalify private blur overlay ضمن التطبيقات التي تم تنزيلها.",
    accessibilityGuideStepEnable = "فعّل المفتاح، وافق على رسالة Android، ثم ارجع إلى Halalify.",
    accessibilityGuideStepReturn = "بعد العودة، ستظهر تلقائيًا نافذة السماح بمشاركة الشاشة.",
    accessibilityGuideOpenSystem = "فتح Accessibility",
    accessibilityGuideNotNow = "ليس الآن",
    accessibilityGuideSettingsTitle = "Accessibility",
    accessibilityGuideDownloadedApps = "Downloaded apps",
    accessibilityGuideOff = "Off",
    accessibilityGuideTapHint = "اضغط هنا",
)

private fun uiStrings(language: AppLanguage): UiStrings =
    if (language == AppLanguage.ARABIC) ArabicUi else EnglishUi

private fun openSupportLink(context: Context, url: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)),
        )
    } catch (_: ActivityNotFoundException) {
        // There is no browser available on this device.
    }
}

private fun BlurTarget.localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        if (this == BlurTarget.FEMALE) "أنثى" else "ذكر"
    } else {
        title
    }

private fun BlurTarget.localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        if (this == BlurTarget.FEMALE) {
            "حجب العناصر المصنفة كأنثى."
        } else {
            "حجب العناصر المصنفة كذكر."
        }
    } else {
        description
    }

private fun BlurStyle.localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        when (this) {
            BlurStyle.SOFT_BLUR -> "بلور ناعم"
            BlurStyle.PIXELATED -> "مربعات"
            BlurStyle.SOLID -> "تغطية كاملة"
        }
    } else {
        title
    }

private fun BlurStyle.localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        when (this) {
            BlurStyle.SOFT_BLUR -> "بلور ناعم منخفض التفاصيل يمزج المنطقة المحمية."
            BlurStyle.PIXELATED -> "مربعات حجب صغيرة تركز على العنصر المكتشف."
            BlurStyle.SOLID -> "تغطية سوداء كاملة لأقصى قدر من الخصوصية."
        }
    } else {
        description
    }

private fun AppThemeMode.localizedTitle(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        when (this) {
            AppThemeMode.NORMAL -> "تلقائي"
            AppThemeMode.DARK -> "داكن"
            AppThemeMode.LIGHT -> "فاتح"
        }
    } else {
        title
    }

private fun AppThemeMode.localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.ARABIC) {
        when (this) {
            AppThemeMode.NORMAL -> "اتباع مظهر الهاتف الفاتح أو الداكن."
            AppThemeMode.DARK -> "استخدام المظهر الأخضر الداكن دائمًا."
            AppThemeMode.LIGHT -> "استخدام المظهر الأخضر الفاتح دائمًا."
        }
    } else {
        description
    }
@Composable
internal fun HalalifyApp(
    initialSettings: BlurSettings,
    captureState: CaptureUiState,
    onSave: (BlurSettings) -> Unit,
    onStartCapture: (BlurSettings) -> Unit,
    onStopCapture: () -> Unit,
    onStartIsolation: (BlurSettings) -> Unit = {},
    onWebsiteProtectionChange: (Boolean, BlurSettings) -> Unit = { _, _ -> },
    websiteFilterEnabled: Boolean = initialSettings.blockAdultSites,
    accessibilityGuideVisible: Boolean = false,
    onAccessibilityGuideContinue: () -> Unit = {},
    onAccessibilityGuideDismiss: () -> Unit = {},
) {
    var settings by remember(initialSettings) {
        mutableStateOf(
            initialSettings.copy(
                isolateMusic = initialSettings.isolateMusic && MUSIC_ISOLATION_AVAILABLE,
            ),
        )
    }
    var showingSettings by remember { mutableStateOf(false) }
    var showingFirstRunGuide by remember(initialSettings.hasSeenSetupGuide) {
        mutableStateOf(false)
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val displayName = runCatching {
                val cursor = context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null,
                )
                cursor?.use {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0 && it.moveToFirst()) it.getString(index) else null
                }
            }.getOrNull() ?: uri.lastPathSegment ?: "selected_media"
            settings = settings.copy(
                musicSourceUri = uri.toString(),
                musicSourceFileName = displayName,
            )
        },
    )

    LaunchedEffect(settings, websiteFilterEnabled, captureState.isCapturing) {
        val selectedWebsiteProtection = if (captureState.isCapturing) {
            websiteFilterEnabled
        } else {
            settings.blockAdultSites
        }
        onSave(settings.copy(blockAdultSites = selectedWebsiteProtection))
    }

    HalalifyTheme(themeMode = settings.themeMode, language = settings.language) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    AppHeader(
                        showingSettings = showingSettings,
                        language = settings.language,
                        onOpenSettings = { showingSettings = true },
                        onNavigateBack = { showingSettings = false },
                    )
                },
            ) { innerPadding ->
                if (showingSettings) {
                    SettingsScreen(
                        contentPadding = innerPadding,
                        settings = settings,
                        captureState = captureState,
                        websiteFilterEnabled = websiteFilterEnabled,
                        language = settings.language,
                        onSettingsChange = { settings = it },
                        onWebsiteProtectionChange = onWebsiteProtectionChange,
                        onOpenFilePicker = {
                            filePickerLauncher.launch(arrayOf("audio/*", "video/*"))
                        },
                        onStartIsolation = { onStartIsolation(settings) },
                    )
                } else {
                    HomeScreen(
                        contentPadding = innerPadding,
                        settings = settings,
                        captureState = captureState,
                        language = settings.language,
                        onSettingsChange = { settings = it },
                        onStartCapture = {
                            if (!settings.hasSeenSetupGuide) {
                                showingFirstRunGuide = true
                            } else {
                                onStartCapture(settings)
                            }
                        },
                        onStopCapture = onStopCapture,
                    )
                }
            }

            if (showingFirstRunGuide) {
                FirstRunGuideDialog(
                    ui = uiStrings(settings.language),
                    onOpenSettings = {
                        val updatedSettings = settings.copy(hasSeenSetupGuide = true)
                        settings = updatedSettings
                        onSave(updatedSettings)
                        showingFirstRunGuide = false
                        showingSettings = true
                    },
                    onContinue = {
                        val updatedSettings = settings.copy(hasSeenSetupGuide = true)
                        settings = updatedSettings
                        onSave(updatedSettings)
                        showingFirstRunGuide = false
                        onStartCapture(updatedSettings)
                    },
                    onDismiss = { showingFirstRunGuide = false },
                )
            }

            if (accessibilityGuideVisible) {
                AccessibilityGuideDialog(
                    ui = uiStrings(settings.language),
                    onOpenSystemSettings = onAccessibilityGuideContinue,
                    onDismiss = onAccessibilityGuideDismiss,
                )
            }
    }
}

@Composable
private fun FirstRunGuideDialog(
    ui: UiStrings,
    onOpenSettings: () -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = ui.firstRunTitle,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = ui.firstRunDescription,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                FirstRunGuideStep(number = "1", text = ui.firstRunStepProfile)
                FirstRunGuideStep(number = "2", text = ui.firstRunStepPermissions)
                FirstRunGuideStep(number = "3", text = ui.firstRunStepStart)
            }
        },
        confirmButton = {
            Button(onClick = onOpenSettings) {
                Text(ui.firstRunOpenSettings)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismiss) {
                    Text(ui.firstRunNotNow)
                }
                TextButton(onClick = onContinue) {
                    Text(ui.firstRunContinue)
                }
            }
        },
    )
}

@Composable
private fun FirstRunGuideStep(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                color = Accent,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AccessibilityGuideDialog(
    ui: UiStrings,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = ui.accessibilityGuideTitle,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = ui.accessibilityGuideDescription,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                AccessibilityGuidePreviewSequence(ui)
                FirstRunGuideStep(number = "1", text = ui.accessibilityGuideStepOpen)
                FirstRunGuideStep(number = "2", text = ui.accessibilityGuideStepEnable)
                FirstRunGuideStep(number = "3", text = ui.accessibilityGuideStepReturn)
            }
        },
        confirmButton = {
            Button(onClick = onOpenSystemSettings) {
                Text(ui.accessibilityGuideOpenSystem)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(ui.accessibilityGuideNotNow)
            }
        },
    )
}

@Composable
private fun AccessibilityGuidePreviewSequence(ui: UiStrings) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AccessibilityGuidePreviewCard(number = 1) {
            AccessibilitySettingsPreview(ui)
        }
        AccessibilityGuidePreviewCard(number = 2) {
            AccessibilityPermissionPreview(ui)
        }
        AccessibilityGuidePreviewCard(number = 3) {
            AccessibilityReturnPreview(ui)
        }
    }
}

@Composable
private fun AccessibilityGuidePreviewCard(
    number: Int,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppSurfaceHigh.copy(alpha = 0.35f))
            .border(1.dp, Outline, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                color = Accent,
                fontWeight = FontWeight.Bold,
            )
        }
        content()
    }
}

@Composable
private fun AccessibilityPermissionPreview(ui: UiStrings) {
    val settingsBackground = Color(0xFFF5F3FC)
    val settingsText = Color(0xFF282632)
    val settingsSecondary = Color(0xFF68749A)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(settingsBackground)
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ui.accessibilityGuideSettingsTitle,
                    color = settingsText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = ui.accessibilityGuideOff,
                    color = settingsSecondary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                text = ui.accessibilityGuideDownloadedApps,
                color = settingsSecondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White)
                    .border(2.dp, Accent, RoundedCornerShape(11.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ui.accessibilityGuideSettingsTitle,
                        color = settingsText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = ui.accessibilityGuideOff,
                        color = settingsSecondary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 28.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(settingsSecondary.copy(alpha = 0.45f))
                        .padding(3.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
            Text(
                text = ui.accessibilityGuideTapHint,
                color = StopRed,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun AccessibilityReturnPreview(ui: UiStrings) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AppSurface)
            .border(1.dp, Outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = String(charArrayOf(0x48)),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = ui.settings,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = ui.accessibilityGuideStepReturn,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentSoft)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = ui.accessibilityGuideOpenSystem,
                    color = Accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AccessibilitySettingsPreview(ui: UiStrings) {
    val settingsBackground = Color(0xFFF5F3FC)
    val settingsText = Color(0xFF282632)
    val settingsSecondary = Color(0xFF68749A)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(settingsBackground)
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "‹",
                    color = settingsText,
                    fontSize = 28.sp,
                    lineHeight = 28.sp,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = ui.accessibilityGuideSettingsTitle,
                    color = settingsText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = ui.accessibilityGuideDownloadedApps,
                color = settingsSecondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White)
                    .border(2.dp, Accent, RoundedCornerShape(11.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D8B73)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "H",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halalify private blur overlay",
                        color = settingsText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = ui.accessibilityGuideOff,
                        color = settingsText.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Text(
                    text = "›",
                    color = Accent,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = ui.accessibilityGuideTapHint,
                color = StopRed,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun HomeScreen(
    contentPadding: PaddingValues,
    settings: BlurSettings,
    captureState: CaptureUiState,
    language: AppLanguage,
    onSettingsChange: (BlurSettings) -> Unit,
    onStartCapture: () -> Unit,
    onStopCapture: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CaptureStatusCard(
            captureState = captureState,
            language = language,
            onToggleProtection = {
                if (captureState.isCapturing) onStopCapture() else onStartCapture()
            },
        )
        GenderBar(
            selected = settings.target,
            language = language,
            enabled = !captureState.isCapturing,
            onSelect = { target -> onSettingsChange(settings.copy(target = target)) },
        )
        BlurStyleSelector(
            selected = settings.style,
            enabled = true,
            language = language,
            onSelect = { style -> onSettingsChange(settings.copy(style = style)) },
        )
        BlurIntensitySelector(
            intensity = settings.intensity,
            enabled = true,
            language = language,
            onIntensityChange = { intensity ->
                onSettingsChange(settings.copy(intensity = intensity))
            },
        )
    }
}

@Composable
private fun SettingsScreen(
    contentPadding: PaddingValues,
    settings: BlurSettings,
    captureState: CaptureUiState,
    websiteFilterEnabled: Boolean,
    language: AppLanguage,
    onSettingsChange: (BlurSettings) -> Unit,
    onWebsiteProtectionChange: (Boolean, BlurSettings) -> Unit,
    onOpenFilePicker: () -> Unit,
    onStartIsolation: () -> Unit,
) {
    var showThemeEditor by remember { mutableStateOf(false) }
    var showLanguageEditor by remember { mutableStateOf(false) }
    val ui = uiStrings(language)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            SectionHeading(
                eyebrow = ui.settings,
                title = ui.settingsTitle,
                description = ui.settingsDescription,
            )
        }

        item {
            SettingsSectionTitle(
                icon = R.drawable.ic_security,
                title = ui.monitoring,
                description = ui.monitoringDescription,
            )
        }

        item {
            PreferenceCard(enabled = true) {
                PreferenceToggle(
                    icon = R.drawable.ic_image,
                    title = ui.images,
                    description = ui.imagesDescription,
                    checked = settings.blurImages,
                    enabled = !captureState.isCapturing,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(blurImages = enabled))
                    },
                )
                HorizontalDivider(color = Outline)
                PreferenceToggle(
                    icon = R.drawable.ic_movie,
                    title = ui.video,
                    description = ui.videoDescription,
                    checked = settings.blurVideos,
                    enabled = !captureState.isCapturing,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(blurVideos = enabled))
                    },
                )
                HorizontalDivider(color = Outline)
                PreferenceToggle(
                    icon = R.drawable.ic_music_video,
                    title = ui.musicIsolation,
                    description = ui.musicIsolationDescription,
                    checked = MUSIC_ISOLATION_AVAILABLE && settings.isolateMusic,
                    enabled = MUSIC_ISOLATION_AVAILABLE && !captureState.isCapturing,
                    trailingLabel = if (MUSIC_ISOLATION_AVAILABLE) null else ui.comingSoon,
                    onCheckedChange = { enabled ->
                        if (MUSIC_ISOLATION_AVAILABLE) {
                            onSettingsChange(settings.copy(isolateMusic = enabled))
                        }
                    },
                )
            }
        }

        if (!MUSIC_ISOLATION_AVAILABLE || settings.isolateMusic) {
            item {
                MusicIsolationSourceCard(
                    settings = settings,
                    language = language,
                    enabled = MUSIC_ISOLATION_AVAILABLE && !captureState.isCapturing,
                    comingSoon = !MUSIC_ISOLATION_AVAILABLE,
                    isolationStatus = captureState.audioStatus,
                    onUrlChange = { url -> onSettingsChange(settings.copy(musicSourceUrl = url)) },
                    onOpenFilePicker = onOpenFilePicker,
                    onStartIsolation = onStartIsolation,
                )
            }
        }

        item {
            val websiteProtectionChecked = if (captureState.isCapturing) {
                websiteFilterEnabled
            } else {
                settings.blockAdultSites
            }
            PreferenceCard(enabled = true) {
                PreferenceToggle(
                    icon = R.drawable.ic_language,
                    title = ui.websiteProtection,
                    description = ui.websiteProtectionDescription,
                    checked = websiteProtectionChecked,
                    enabled = true,
                    trailingLabel = if (websiteProtectionChecked) ui.active else ui.off,
                    onCheckedChange = { enabled ->
                        val updatedSettings = settings.copy(blockAdultSites = enabled)
                        onSettingsChange(updatedSettings)
                        onWebsiteProtectionChange(enabled, updatedSettings)
                    },
                )
            }
        }

        item {
            SettingsSectionTitle(
                icon = R.drawable.ic_palette,
                title = ui.appearance,
                description = ui.appearanceDescription,
            )
        }

        item {
            PreferenceCard(enabled = true) {
                SettingActionRow(
                    icon = R.drawable.ic_palette,
                    title = ui.colorMode,
                    description = settings.themeMode.localizedTitle(language),
                    actionLabel = if (showThemeEditor) ui.done else ui.edit,
                    onAction = { showThemeEditor = !showThemeEditor },
                )
            }
        }

        if (showThemeEditor) {
            item {
                ThemeModeSelector(
                    selected = settings.themeMode,
                    language = language,
                    onSelect = { mode -> onSettingsChange(settings.copy(themeMode = mode)) },
                )
            }
        }

        item {
            PreferenceCard(enabled = true) {
                SettingActionRow(
                    icon = R.drawable.ic_translate,
                    title = ui.language,
                    description = language.title,
                    actionLabel = if (showLanguageEditor) ui.done else ui.edit,
                    onAction = { showLanguageEditor = !showLanguageEditor },
                )
            }
        }

        if (showLanguageEditor) {
            item {
                LanguageSelector(
                    selected = language,
                    onSelect = { selected ->
                        showLanguageEditor = false
                        onSettingsChange(settings.copy(language = selected))
                    },
                )
            }
        }

        item {
            SettingsSectionTitle(
                icon = R.drawable.ic_contact_support,
                title = ui.support,
                description = ui.supportDescription,
            )
        }

        item {
            PreferenceCard(enabled = true) {
                SettingActionRow(
                    icon = R.drawable.ic_payment,
                    title = ui.paypal,
                    description = PAYPAL_SUPPORT_URL,
                    actionLabel = ui.openSupportLink,
                    onAction = { openSupportLink(context, PAYPAL_SUPPORT_URL) },
                )
                HorizontalDivider(color = Outline)
                SettingActionRow(
                    icon = R.drawable.ic_local_cafe,
                    title = ui.buyMeACoffee,
                    description = BUY_ME_A_COFFEE_SUPPORT_URL,
                    actionLabel = ui.openSupportLink,
                    onAction = { openSupportLink(context, BUY_ME_A_COFFEE_SUPPORT_URL) },
                )
            }
        }

        item { PrivacyNote(language = language) }
    }
}

@Composable
private fun AppHeader(
    showingSettings: Boolean,
    language: AppLanguage,
    onOpenSettings: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val ui = uiStrings(language)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showingSettings) {
            HeaderIconButton(
                icon = R.drawable.ic_arrow_back,
                description = ui.back,
                onClick = onNavigateBack,
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = "Halalify",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
        )
        Spacer(Modifier.weight(1f))
        if (!showingSettings) {
            HeaderIconButton(
                icon = R.drawable.ic_settings,
                description = ui.openSettings,
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun HeaderIconButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
) {
    val neu = LocalNeuShadow.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .neuRaised(cornerRadius = 24.dp, shadow = neu, elevation = 5.dp)
            .clip(CircleShape)
            .background(neu.base)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = description
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = TextPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun CaptureStatusCard(
    captureState: CaptureUiState,
    language: AppLanguage,
    onToggleProtection: () -> Unit,
) {
    val ui = uiStrings(language)
    val active = captureState.isCapturing
    val scheme = MaterialTheme.colorScheme
    val neu = LocalNeuShadow.current
    val cardShape = RoundedCornerShape(32.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .neuRaised(cornerRadius = 32.dp, shadow = neu, elevation = 7.dp)
            .clip(cardShape)
            .background(neu.base)
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PowerControl(active = active, onToggle = onToggleProtection)

        Spacer(Modifier.height(16.dp))
        Text(
            text = if (active) ui.heroOn else ui.heroOff,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (active) ui.heroOnHint else ui.heroOffHint,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun PowerControl(
    active: Boolean,
    onToggle: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val neu = LocalNeuShadow.current
    val glowColor = scheme.primary
    val context = LocalContext.current
    val reduceMotion = remember {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()

    val pulseTransition = rememberInfiniteTransition(label = "powerPulse")
    val pulseRaw by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulse",
    )
    val pulse = if (reduceMotion) 0.5f else pulseRaw

    val targetGlow = when {
        pressed -> 1f
        hovered -> 0.72f
        active -> 0.42f + 0.32f * pulse
        else -> 0f
    }
    val glow by animateFloatAsState(targetGlow, tween(220), label = "glow")
    val pressScale by animateFloatAsState(if (pressed) 0.94f else 1f, tween(120), label = "pressScale")

    val fill by animateColorAsState(
        if (active) scheme.primary else neu.base,
        tween(300), label = "powerFill",
    )
    val iconTint by animateColorAsState(
        if (active) scheme.onPrimary else scheme.onSurfaceVariant,
        tween(300), label = "powerIcon",
    )

    Box(modifier = Modifier.size(148.dp), contentAlignment = Alignment.Center) {
        // outer radial bloom
        Box(
            modifier = Modifier
                .matchParentSize()
                .scale(0.5f + 0.55f * glow)
                .background(
                    Brush.radialGradient(
                        listOf(glowColor.copy(alpha = 0.55f * glow), glowColor.copy(alpha = 0f)),
                    ),
                    shape = CircleShape,
                ),
        )
        // animated ring — doubles as the keyboard focus indicator
        Canvas(modifier = Modifier.size(120.dp)) {
            val stroke = if (focused) 3.dp.toPx() else 2.dp.toPx()
            drawCircle(
                color = if (focused) glowColor else glowColor.copy(alpha = 0.10f + 0.6f * glow),
                radius = size.minDimension / 2f - stroke / 2f,
                style = Stroke(width = stroke),
            )
        }
        // the neumorphic knob
        Box(
            modifier = Modifier
                .size(94.dp)
                .scale(pressScale)
                .neuRaised(cornerRadius = 47.dp, shadow = neu, elevation = 10.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(lerp(fill, neu.light, 0.35f), fill),
                        radius = 120f,
                    ),
                )
                .border(1.dp, neu.light.copy(alpha = 0.6f), CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Switch,
                    onClick = onToggle,
                )
                .semantics { stateDescription = if (active) "On" else "Off" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_power),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Composable
private fun SectionHeading(@Suppress("UNUSED_PARAMETER") eyebrow: String, title: String, description: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun SettingsSectionTitle(
    @DrawableRes icon: Int,
    title: String,
    description: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun SettingIcon(@DrawableRes icon: Int) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppSurfaceHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun SettingInfoRow(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    status: String,
) {
    PreferenceCard(enabled = true) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingIcon(icon)
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = status,
                color = Accent,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SettingActionRow(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentSoft,
                contentColor = Accent,
            ),
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * Connected two-segment selector. Choosing Female washes the bar pink from its
 * side fading to neutral; choosing Male washes it blue from the other side.
 */
@Composable
private fun GenderBar(
    selected: BlurTarget,
    enabled: Boolean,
    language: AppLanguage,
    onSelect: (BlurTarget) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val neu = LocalNeuShadow.current
    val shape = RoundedCornerShape(24.dp)
    val thumbShape = RoundedCornerShape(18.dp)
    val female = selected == BlurTarget.FEMALE

    val pink = Color(0xFFE86AA6)
    val blue = Color(0xFF4C9BE0)
    val wash = if (female) pink else blue
    // Logical bias: BiasAlignment flips horizontalBias for RTL and the Row
    // reverses its children, so -1f always lands under the first (Female) label.
    val bias by animateFloatAsState(
        targetValue = if (female) -1f else 1f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "genderThumb",
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.alpha(if (enabled) 1f else 0.5f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(shape)
                .background(lerp(neu.base, neu.dark, 0.16f))
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            // sliding highlight — a soft elliptical glow with no shape, clip or
            // shadow. A circular radial gradient (fades to 0 at its own edge)
            // is stretched wide, so every edge is fully transparent.
            Box(
                modifier = Modifier
                    .align(BiasAlignment(bias, 0f))
                    .fillMaxWidth(0.5f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                        .scale(scaleX = 3.4f, scaleY = 1.05f)
                        .background(
                            Brush.radialGradient(
                                listOf(wash.copy(alpha = 0.34f), wash.copy(alpha = 0f)),
                            ),
                            shape = CircleShape,
                        ),
                )
            }
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .selectableGroup(),
            ) {
                GenderHalf(
                    label = BlurTarget.FEMALE.localizedTitle(language),
                    selected = female,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(BlurTarget.FEMALE) },
                )
                GenderHalf(
                    label = BlurTarget.MALE.localizedTitle(language),
                    selected = !female,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(BlurTarget.MALE) },
                )
            }
        }
        Text(
            text = selected.localizedDescription(language),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GenderHalf(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val textColor by animateColorAsState(
        if (selected) scheme.onSurface else scheme.onSurfaceVariant,
        tween(260), label = "genderText",
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
        )
    }
}

@Composable
private fun TargetSelector(
    selected: BlurTarget,
    enabled: Boolean,
    language: AppLanguage,
    onSelect: (BlurTarget) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .alpha(if (enabled) 1f else 0.55f),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BlurTarget.entries.forEach { option ->
            SelectableTile(
                title = option.localizedTitle(language),
                description = option.localizedDescription(language),
                selected = selected == option,
                enabled = enabled,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(option) },
            )
        }
    }
}

@Composable
private fun SelectableTile(
    title: String,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val fill by animateColorAsState(
        if (selected) AccentSoft else AppSurface, tween(220), label = "tileFill",
    )
    val stroke by animateColorAsState(
        if (selected) Accent else Outline, tween(220), label = "tileStroke",
    )
    Column(
        modifier = modifier
            .shadow(
                elevation = if (selected) 12.dp else 2.dp,
                shape = shape,
                clip = false,
                spotColor = if (selected) Accent.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.2f),
                ambientColor = if (selected) Accent.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.1f),
            )
            .clip(shape)
            .background(fill)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = stroke,
                shape = shape,
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics {
                stateDescription = if (selected) "Selected" else "Not selected"
            }
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            SelectionIndicator(selected = selected)
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 10.dp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 6.dp else 1.5.dp,
                color = if (selected) Accent else TextSecondary,
                shape = CircleShape,
            ),
    )
}

@Composable
private fun PreferenceCard(enabled: Boolean, content: @Composable () -> Unit) {
    val neu = LocalNeuShadow.current
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .neuRaised(cornerRadius = 24.dp, shadow = neu, elevation = 9.dp)
            .clip(shape)
            .background(neu.base),
    ) {
        content()
    }
}

@Composable
private fun PreferenceToggle(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    trailingLabel: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppSurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        trailingLabel?.let { label ->
            Text(
                text = label,
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppBackground,
                checkedTrackColor = Accent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = AppSurfaceHigh,
                uncheckedBorderColor = Outline,
            ),
        )
    }
}

@Composable
private fun MusicIsolationSourceCard(
    settings: BlurSettings,
    language: AppLanguage,
    enabled: Boolean,
    comingSoon: Boolean = false,
    isolationStatus: String?,
    onUrlChange: (String) -> Unit,
    onOpenFilePicker: () -> Unit,
    onStartIsolation: () -> Unit,
) {
    val ui = uiStrings(language)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .neuRaised(cornerRadius = 22.dp, shadow = LocalNeuShadow.current, elevation = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppSurface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ui.musicCardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = ui.musicCardDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (comingSoon) {
                Text(
                    text = ui.comingSoon,
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            } else if (settings.hasMusicIsolationSource) {
                Text(
                    text = ui.ready,
                    color = Accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        OutlinedTextField(
            value = settings.musicSourceUrl,
            onValueChange = onUrlChange,
            enabled = enabled && settings.isolateMusic && !comingSoon,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(ui.mediaUrlPlaceholder) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = Outline,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = Accent,
                focusedPlaceholderColor = TextSecondary,
                unfocusedPlaceholderColor = TextSecondary,
            ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onOpenFilePicker,
                enabled = enabled && settings.isolateMusic && !comingSoon,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppSurfaceHigh,
                    contentColor = TextPrimary,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(ui.chooseFile)
            }
            Text(
                text = settings.musicSourceFileName.ifBlank { ui.noFile },
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Button(
            onClick = onStartIsolation,
            enabled = enabled && settings.isolateMusic && !comingSoon && settings.hasMusicIsolationSource,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = AppBackground,
                disabledContainerColor = AppSurfaceHigh,
                disabledContentColor = TextSecondary,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (comingSoon) {
                    ui.comingSoon
                } else if (settings.isolateMusic && settings.hasMusicIsolationSource) {
                    ui.createSpeechCopy
                } else {
                    ui.addSource
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        isolationStatus?.let { status ->
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LanguageSelector(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neuRaised(cornerRadius = 22.dp, shadow = LocalNeuShadow.current, elevation = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppSurface)
            .padding(14.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppLanguage.entries.forEach { language ->
            val isSelected = language == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) AccentSoft else AppSurfaceHigh)
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) Accent else Outline,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(language) },
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = language.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSelected) Accent else TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                SelectionIndicator(selected = isSelected)
            }
        }
    }
}

@Composable
private fun ThemeModeSelector(
    selected: AppThemeMode,
    language: AppLanguage,
    onSelect: (AppThemeMode) -> Unit,
) {
    val ui = uiStrings(language)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neuRaised(cornerRadius = 22.dp, shadow = LocalNeuShadow.current, elevation = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppSurface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = ui.colorMode,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppThemeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) AccentSoft else AppSurfaceHigh)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Accent else Outline,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(mode) },
                        )
                        .semantics {
                            stateDescription = if (isSelected) "Selected" else "Not selected"
                        }
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SelectionIndicator(selected = isSelected)
                    Text(
                        text = mode.localizedTitle(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) Accent else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Text(
            text = selected.localizedDescription(language),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}
@Composable
private fun BlurStyleSelector(
    selected: BlurStyle,
    enabled: Boolean,
    language: AppLanguage,
    onSelect: (BlurStyle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BlurStyle.entries.forEach { option ->
                BlurStyleTile(
                    style = option,
                    selected = selected == option,
                    enabled = enabled,
                    language = language,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(option) },
                )
            }
        }
        Text(
            text = selected.localizedDescription(language),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BlurStyleTile(
    style: BlurStyle,
    selected: Boolean,
    enabled: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val neu = LocalNeuShadow.current
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val shape = RoundedCornerShape(18.dp)
    val labelColor by animateColorAsState(
        if (selected) Accent else TextPrimary, tween(220), label = "styleLabel",
    )
    val container = if (selected) {
        modifier
            .then(if (dark) Modifier.glow(Accent, cornerRadius = 18.dp, radius = 16.dp, alpha = 0.5f) else Modifier)
            .clip(shape)
            .background(neu.base)
            .neuInset(neu, intensity = 0.9f)
            .border(1.5.dp, Accent.copy(alpha = 0.7f), shape)
    } else {
        modifier
            .neuRaised(cornerRadius = 18.dp, shadow = neu, elevation = 5.dp)
            .clip(shape)
            .background(neu.base)
    }
    Column(
        modifier = container
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics {
                stateDescription = if (selected) "Selected" else "Not selected"
            }
            .padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            BlurStylePreview(style = style)
        }
        Text(
            text = style.localizedTitle(language),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun BlurStylePreview(style: BlurStyle) {
    val previewShape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(previewShape)
            .background(AppSurfaceHigh),
    ) {
        when (style) {
            BlurStyle.SOFT_BLUR -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFB7C7C5),
                                    Color(0xFFE29B62),
                                    Color(0xFF365D78),
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                )
            }

            BlurStyle.PIXELATED -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                ) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        PreviewBlock(Color(0xFF8A664D), Modifier.weight(1f))
                        PreviewBlock(Color(0xFFC88255), Modifier.weight(1f))
                        PreviewBlock(Color(0xFF6A89A8), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        PreviewBlock(Color(0xFF5C6C76), Modifier.weight(1f))
                        PreviewBlock(Color(0xFFB36D49), Modifier.weight(1f))
                        PreviewBlock(Color(0xFF315A82), Modifier.weight(1f))
                    }
                }
            }

            BlurStyle.SOLID -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black),
                )
            }
        }
    }
}

@Composable
private fun PreviewBlock(color: Color, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color),
    )
}

@Composable
private fun BlurIntensitySelector(
    intensity: Float,
    enabled: Boolean,
    language: AppLanguage,
    onIntensityChange: (Float) -> Unit,
) {
    val ui = uiStrings(language)
    val neu = LocalNeuShadow.current
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val displayedIntensity = normalizeBlurIntensity(intensity)
    val level = (displayedIntensity * 4f).roundToInt() + 1

    fun setLevel(lvl: Int) {
        if (enabled) onIntensityChange((lvl.coerceIn(1, 5) - 1) / 4f)
    }
    fun levelAt(xFraction: Float): Int {
        val f = if (rtl) 1f - xFraction else xFraction
        return (f.coerceIn(0f, 1f) * 5f).toInt().coerceIn(0, 4) + 1
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .neuRaised(cornerRadius = 22.dp, shadow = neu, elevation = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppSurface)
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ui.blurStrength,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = when {
                        level >= 4 -> ui.denseProtection
                        level <= 2 -> ui.lightProtection
                        else -> ui.balancedProtection
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
            Text(
                text = ui.levelLabel(level),
                style = MaterialTheme.typography.titleMedium,
                color = Accent,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset -> setLevel(levelAt(offset.x / size.width)) }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures { change, _ ->
                        setLevel(levelAt(change.position.x / size.width))
                        change.consume()
                    }
                }
                .semantics {
                    contentDescription = ui.blurStrength
                    stateDescription = ui.levelLabel(level)
                    progressBarRangeInfo =
                        ProgressBarRangeInfo(displayedIntensity, MIN_BLUR_INTENSITY..1f, 3)
                    setProgress { target -> onIntensityChange(target); true }
                },
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            for (i in 1..5) {
                val filled = i <= level
                val barColor by animateColorAsState(
                    targetValue = if (filled) Accent else lerp(neu.base, neu.dark, 0.14f),
                    animationSpec = tween(180),
                    label = "levelBar$i",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((18 + (i - 1) * 6).dp)
                            .then(
                                if (filled && dark) {
                                    Modifier.glow(Accent, cornerRadius = 7.dp, radius = 12.dp, alpha = 0.5f)
                                } else {
                                    Modifier
                                },
                            )
                            .clip(RoundedCornerShape(7.dp))
                            .background(barColor)
                            .then(if (!filled) Modifier.neuInset(neu, intensity = 0.55f) else Modifier),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenPreview(jpeg: ByteArray, language: AppLanguage) {
    val ui = uiStrings(language)
    Column {
        SectionHeading(
            eyebrow = "LIVE PREVIEW",
            title = ui.protectedScreen,
            description = ui.protectedScreenDescription,
        )
        Spacer(Modifier.height(14.dp))
        AndroidView(
            factory = {
                ImageView(it).apply {
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }
            },
            update = { view ->
                view.setImageBitmap(BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size))
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .neuRaised(cornerRadius = 22.dp, shadow = LocalNeuShadow.current, elevation = 8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AppSurface),
        )
    }
}

@Composable
private fun PrivacyNote(language: AppLanguage) {
    val ui = uiStrings(language)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppSurface.copy(alpha = 0.65f))
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Accent),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = ui.privateTitle,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = ui.privateDescription,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}
