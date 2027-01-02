package com.music.morphix

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import com.music.morphix.data.settings.AppSettings
import com.music.morphix.data.settings.ThemeMode

/**
 * The home-screen icon choices. Each is an `<activity-alias>` in the manifest
 * carrying the launcher intent filter; exactly one is enabled at a time.
 *
 * [Default] and [MorphixDark] use the true adaptive icon layers from `app-icon/`
 * so every Android launcher (Pixel circle, Samsung squircle, Xiaomi/OnePlus
 * rounded square, teardrop, APK preview lists) masks them cleanly with zero
 * clipping. [applyAutoIfEnabled] runs on launch when Auto mode is enabled so
 * fresh installs automatically match the phone's theme and native icon shape.
 */
enum class AppIcon(val alias: String, val iconRes: Int, val labelRes: Int, val previewRes: Int? = null) {
    Default("LauncherDefault", R.mipmap.ic_launcher, R.string.app_icon_default),
    MorphixDark("LauncherMorphixDark", R.mipmap.ic_morphix_dark, R.string.app_icon_morphix_dark),
    Monochrome("LauncherMonochrome", R.mipmap.ic_monochrome, R.string.app_icon_monochrome),
    LiquidGlass("LauncherGlassLight", R.mipmap.ic_liquid_glass, R.string.app_icon_liquid_glass, R.mipmap.ic_liquid_glass_foreground),
    LiquidGlassDark("LauncherGlassDark", R.mipmap.ic_liquid_glass_dark, R.string.app_icon_liquid_glass_dark, R.mipmap.ic_liquid_glass_dark_foreground),
    LiquidGlassClear("LauncherGlassClear", R.mipmap.ic_liquid_glass_clear, R.string.app_icon_liquid_glass_clear, R.mipmap.ic_liquid_glass_clear_foreground),
    LiquidGlassClearDark("LauncherGlassClearDark", R.mipmap.ic_liquid_glass_clear_dark, R.string.app_icon_liquid_glass_clear_dark, R.mipmap.ic_liquid_glass_clear_dark_foreground),
    SamsungGlass("LauncherSamsungGlass", R.mipmap.ic_samsung_glass, R.string.app_icon_samsung_glass, R.mipmap.ic_samsung_glass_foreground),
    SamsungGlassDark("LauncherSamsungGlassDark", R.mipmap.ic_samsung_glass_dark, R.string.app_icon_samsung_glass_dark, R.mipmap.ic_samsung_glass_dark_foreground),
    SamsungGlassClear("LauncherSamsungGlassClear", R.mipmap.ic_samsung_glass_clear, R.string.app_icon_samsung_glass_clear, R.mipmap.ic_samsung_glass_clear_foreground),
    SamsungGlassClearDark("LauncherSamsungGlassClearDark", R.mipmap.ic_samsung_glass_clear_dark, R.string.app_icon_samsung_glass_clear_dark, R.mipmap.ic_samsung_glass_clear_dark_foreground),
    PixelGlass("LauncherPixelGlass", R.mipmap.ic_pixel_glass, R.string.app_icon_pixel_glass, R.mipmap.ic_pixel_glass_foreground),
    PixelGlassDark("LauncherPixelGlassDark", R.mipmap.ic_pixel_glass_dark, R.string.app_icon_pixel_glass_dark, R.mipmap.ic_pixel_glass_dark_foreground),
    PixelGlassClear("LauncherPixelGlassClear", R.mipmap.ic_pixel_glass_clear, R.string.app_icon_pixel_glass_clear, R.mipmap.ic_pixel_glass_clear_foreground),
    PixelGlassClearDark("LauncherPixelGlassClearDark", R.mipmap.ic_pixel_glass_clear_dark, R.string.app_icon_pixel_glass_clear_dark, R.mipmap.ic_pixel_glass_clear_dark_foreground),
    NeonSilver("LauncherNeonSilver", R.mipmap.ic_neon_silver, R.string.app_icon_neon_silver, R.mipmap.ic_neon_silver_foreground),
    NeonCyan("LauncherNeonCyan", R.mipmap.ic_neon_cyan, R.string.app_icon_neon_cyan, R.mipmap.ic_neon_cyan_foreground),
    NeonViolet("LauncherNeonViolet", R.mipmap.ic_neon_violet, R.string.app_icon_neon_violet, R.mipmap.ic_neon_violet_foreground),
    SamsungNeonSilver("LauncherSamsungNeonSilver", R.mipmap.ic_samsung_neon_silver, R.string.app_icon_samsung_neon_silver, R.mipmap.ic_samsung_neon_silver_foreground),
    SamsungNeonCyan("LauncherSamsungNeonCyan", R.mipmap.ic_samsung_neon_cyan, R.string.app_icon_samsung_neon_cyan, R.mipmap.ic_samsung_neon_cyan_foreground),
    SamsungNeonViolet("LauncherSamsungNeonViolet", R.mipmap.ic_samsung_neon_violet, R.string.app_icon_samsung_neon_violet, R.mipmap.ic_samsung_neon_violet_foreground),
    PixelNeonSilver("LauncherPixelNeonSilver", R.mipmap.ic_pixel_neon_silver, R.string.app_icon_pixel_neon_silver, R.mipmap.ic_pixel_neon_silver_foreground),
    PixelNeonCyan("LauncherPixelNeonCyan", R.mipmap.ic_pixel_neon_cyan, R.string.app_icon_pixel_neon_cyan, R.mipmap.ic_pixel_neon_cyan_foreground),
    PixelNeonViolet("LauncherPixelNeonViolet", R.mipmap.ic_pixel_neon_violet, R.string.app_icon_pixel_neon_violet, R.mipmap.ic_pixel_neon_violet_foreground);

    private fun component(context: Context) =
        ComponentName(context.packageName, "com.music.morphix.$alias")

    companion object {
        private const val PREF_NAME = "morphix_app_icon"
        private const val KEY_AUTO = "auto_match_phone"

        private fun prefs(context: Context) =
            context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        fun isAuto(context: Context): Boolean =
            prefs(context).getBoolean(KEY_AUTO, true)

        fun setAuto(context: Context, enabled: Boolean): AppIcon {
            prefs(context).edit().putBoolean(KEY_AUTO, enabled).apply()
            return if (enabled) applyAuto(context) else current(context)
        }

        /** Human-readable description of the detected phone brand and adaptive mask shape. */
        fun detectedShapeLabel(): String {
            val mfr = Build.MANUFACTURER.orEmpty().trim()
            val lower = mfr.lowercase()
            return when {
                lower.contains("samsung") -> "Samsung · Adaptive Squircle"
                lower.contains("google") -> "Pixel · Adaptive Circle"
                lower.contains("xiaomi") || lower.contains("redmi") || lower.contains("poco") ->
                    "Xiaomi · Adaptive Rounded"
                lower.contains("oneplus") -> "OnePlus · Adaptive Fit"
                lower.contains("realme") || lower.contains("oppo") || lower.contains("vivo") ->
                    "${mfr.replaceFirstChar { it.uppercase() }} · Adaptive Fit"
                lower.contains("nothing") || lower.contains("motorola") ->
                    "${mfr.replaceFirstChar { it.uppercase() }} · Adaptive Circle"
                mfr.isNotBlank() ->
                    "${mfr.replaceFirstChar { it.uppercase() }} · Adaptive Fit"
                else -> "Adaptive Fit · matches your launcher"
            }
        }

        /** Picks the adaptive Morphix icon matching the phone's light/dark theme. */
        fun recommendedForDevice(context: Context): AppIcon {
            val dark = when (runCatching { AppSettings.themeMode.value }.getOrDefault(ThemeMode.LIGHT)) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> {
                    val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    uiMode == Configuration.UI_MODE_NIGHT_YES
                }
            }
            return if (dark) MorphixDark else Default
        }

        /** Automatically applies the recommended icon if Auto mode is active. */
        fun applyAutoIfEnabled(context: Context) {
            if (!isAuto(context)) return
            applyAuto(context)
        }

        /** Enables the recommended icon for the device if it is not already active. */
        fun applyAuto(context: Context): AppIcon {
            val target = recommendedForDevice(context)
            if (current(context) != target) {
                applyInternal(context, target)
            }
            return target
        }

        fun current(context: Context): AppIcon {
            val pm = context.packageManager
            return entries.firstOrNull {
                pm.getComponentEnabledSetting(it.component(context)) ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } ?: Default
        }

        /**
         * Manually selects [icon] and turns off Auto mode.
         * Enables [icon] before disabling the rest so there is never a moment with no launcher entry.
         */
        fun apply(context: Context, icon: AppIcon) {
            prefs(context).edit().putBoolean(KEY_AUTO, false).apply()
            applyInternal(context, icon)
        }

        private fun applyInternal(context: Context, icon: AppIcon) {
            val pm = context.packageManager
            pm.setComponentEnabledSetting(
                icon.component(context),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            entries.filter { it != icon }.forEach {
                pm.setComponentEnabledSetting(
                    it.component(context),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }
}
