package juniar.nicolas.pokelens.core.common

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class SettingsEnumsTest : StringSpec({
    "AppThemeMode falls back to SYSTEM for unknown or null storage value" {
        AppThemeMode.fromStorage("DARK") shouldBe AppThemeMode.DARK
        AppThemeMode.fromStorage("LIGHT") shouldBe AppThemeMode.LIGHT
        AppThemeMode.fromStorage("invalid") shouldBe AppThemeMode.SYSTEM
        AppThemeMode.fromStorage(null) shouldBe AppThemeMode.SYSTEM
    }

    "AppLanguage resolves from tag and returns null for unknown" {
        AppLanguage.fromTag("id") shouldBe AppLanguage.INDONESIAN
        AppLanguage.fromTag("en") shouldBe AppLanguage.ENGLISH
        AppLanguage.fromTag("fr") shouldBe null
        AppLanguage.fromTag(null) shouldBe null
    }
})
