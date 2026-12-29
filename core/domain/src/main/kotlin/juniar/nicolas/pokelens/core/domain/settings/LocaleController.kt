package juniar.nicolas.pokelens.core.domain.settings

/** Port for applying an app locale; implemented differently per Android API level. */
fun interface LocaleController {
    fun apply(tag: String)
}
