package msq.musiqulapi.lib

private const val WHITESPACE_OUTSIDE_SPACE_SEPARATOR = "\t\n\u000B\u000C\r\u2028\u2029\uFEFF"

/**
 * JavaScript の String.prototype.trim と同じ文字を前後から取り除く。
 * 画面の入力（zod の trim）と同じ文字を空白とみなすためで、Kotlin の trim とは
 * U+FEFF と U+001C〜U+001F の扱いが違う
 */
fun String.trimWhitespace(): String = trim {
  it in WHITESPACE_OUTSIDE_SPACE_SEPARATOR || it.category == CharCategory.SPACE_SEPARATOR
}
