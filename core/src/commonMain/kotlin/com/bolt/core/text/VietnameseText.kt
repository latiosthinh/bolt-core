package com.bolt.core.text

/**
 * Vietnamese-aware diacritic folding and title normalization shared across search, dedupe, and sorting.
 */
object VietnameseText {
    private val CHAR_MAP = mapOf(
        'à' to 'a', 'á' to 'a', 'ả' to 'a', 'ã' to 'a', 'ạ' to 'a',
        'ă' to 'a', 'ằ' to 'a', 'ắ' to 'a', 'ẳ' to 'a', 'ẵ' to 'a', 'ặ' to 'a',
        'â' to 'a', 'ầ' to 'a', 'ấ' to 'a', 'ẩ' to 'a', 'ẫ' to 'a', 'ậ' to 'a',
        'è' to 'e', 'é' to 'e', 'ẻ' to 'e', 'ẽ' to 'e', 'ẹ' to 'e',
        'ê' to 'e', 'ề' to 'e', 'ế' to 'e', 'ể' to 'e', 'ễ' to 'e', 'ệ' to 'e',
        'ì' to 'i', 'í' to 'i', 'ỉ' to 'i', 'ĩ' to 'i', 'ị' to 'i',
        'ò' to 'o', 'ó' to 'o', 'ỏ' to 'o', 'õ' to 'o', 'ọ' to 'o',
        'ô' to 'o', 'ồ' to 'o', 'ố' to 'o', 'ổ' to 'o', 'ỗ' to 'o', 'ộ' to 'o',
        'ơ' to 'o', 'ờ' to 'o', 'ớ' to 'o', 'ở' to 'o', 'ỡ' to 'o', 'ợ' to 'o',
        'ù' to 'u', 'ú' to 'u', 'ủ' to 'u', 'ũ' to 'u', 'ụ' to 'u',
        'ư' to 'u', 'ừ' to 'u', 'ứ' to 'u', 'ử' to 'u', 'ữ' to 'u', 'ự' to 'u',
        'ỳ' to 'y', 'ý' to 'y', 'ỷ' to 'y', 'ỹ' to 'y', 'ỵ' to 'y',
        'đ' to 'd'
    )

    /** Lowercases, strips Vietnamese diacritics, and collapses repeated spaces. */
    fun fold(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val out = StringBuilder(input.length)
        var prevSpace = true
        for (ch in input.lowercase()) {
            val mapped = CHAR_MAP[ch] ?: ch
            if (mapped.isWhitespace()) {
                if (!prevSpace) {
                    out.append(' ')
                    prevSpace = true
                }
            } else {
                out.append(mapped)
                prevSpace = false
            }
        }
        return out.toString().trim()
    }

    /** Produces a stable cross-source deduplication key (title without trailing "(YYYY)" + year). */
    fun dedupeKey(title: String?, year: Int?): String {
        val cleaned = fold(title).replace(Regex("\\s*\\((19|20)\\d{2}\\)\\s*$"), "").trim()
        return if (year != null && year > 1900) "$cleaned|$year" else cleaned
    }
}
