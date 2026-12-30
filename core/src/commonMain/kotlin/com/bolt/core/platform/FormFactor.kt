package com.bolt.core.platform

/**
 * Target device form factor shared across Android (TV, Tablet, Phone) and Apple (iOS, iPadOS).
 */
enum class FormFactor(val queryValue: String, val isTouchPrimary: Boolean) {
    TV("tv", isTouchPrimary = false),
    TABLET("tablet", isTouchPrimary = true),
    PHONE("phone", isTouchPrimary = true);

    companion object {
        const val TABLET_MIN_WIDTH_DP = 600

        /**
         * Resolves the runtime form factor from platform signals.
         * TV always wins over screen width; otherwise smallestWidth >= 600dp selects TABLET.
         */
        fun resolve(isTv: Boolean, smallestWidthDp: Int): FormFactor = when {
            isTv -> TV
            smallestWidthDp >= TABLET_MIN_WIDTH_DP -> TABLET
            else -> PHONE
        }

        fun fromQuery(value: String?): FormFactor? = when (value?.trim()?.lowercase()) {
            "tv" -> TV
            "tablet", "ipad" -> TABLET
            "phone", "mobile", "iphone" -> PHONE
            else -> null
        }
    }
}

/**
 * Builds the canonical WebView launch URL carrying both backend API origin and detected form factor.
 */
object BoltLaunchUrl {
    fun build(entryPoint: String, apiBase: String, formFactor: FormFactor): String {
        val separator = if ('?' in entryPoint) '&' else '?'
        return "$entryPoint${separator}api=${encodeQueryComponent(apiBase)}&platform=${formFactor.queryValue}"
    }

    private fun encodeQueryComponent(raw: String): String {
        val sb = StringBuilder(raw.length + 16)
        for (b in raw.encodeToByteArray()) {
            val c = b.toInt() and 0xFF
            val safe = (c in 'a'.code..'z'.code) ||
                (c in 'A'.code..'Z'.code) ||
                (c in '0'.code..'9'.code) ||
                c == '-'.code || c == '_'.code || c == '.'.code || c == '~'.code
            if (safe) {
                sb.append(c.toChar())
            } else {
                sb.append('%')
                sb.append("0123456789ABCDEF"[c ushr 4])
                sb.append("0123456789ABCDEF"[c and 0x0F])
            }
        }
        return sb.toString()
    }
}

expect fun currentEpochMillis(): Long
