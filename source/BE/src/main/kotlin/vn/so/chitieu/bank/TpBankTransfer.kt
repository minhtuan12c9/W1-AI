package vn.so.chitieu.bank

import java.text.Normalizer
import java.util.Locale

internal data class TpBankTransfer(val amount: Long, val reference: String)

/** Recognizes the TPBank debit and balance format observed on the test phone. */
internal object TpBankTransferParser {
    private val fields = Regex("""(?:^|(?<=\s))(ps|sd(?:\s+kha\s+dung)?|nd|so\s+gd)\s*:""")
    private val unsupported = Regex("""\b(otp|ma xac thuc|that bai|khong thanh cong|dang xu ly|cho xu ly|tu choi|hoan tien|dao giao dich)\b""")
    private val outgoing = Regex("""^[-\u2212]\s*([0-9]+(?:[.,][0-9]+)*)(?:\s*(?:vnd|d))?$""")
    private val transferPurpose = Regex("""\bchuyen\s+tien\b""")
    private val bankReference = Regex("""[0-9]{3}[a-z][0-9]{12}""")
    private val vnd = Regex("""[0-9]\s*(?:vnd|d)$""")
    private val thousands = Regex("""[0-9]{1,3}([.,])[0-9]{3}(?:\1[0-9]{3})*""")

    fun parse(raw: String, title: String): TpBankTransfer? {
        val text = normalize(raw)
        if (unsupported.containsMatchIn(text) || unsupported.containsMatchIn(normalize(title))) return null
        val positions = fields.findAll(text).toList()
        val values = mutableMapOf<String, String>()
        positions.forEachIndexed { index, match ->
            val name = match.groupValues[1].replace(Regex("""\s+"""), " ")
            val last = positions.getOrNull(index + 1)?.range?.first ?: text.length
            if (values.put(name, text.substring(match.range.last + 1, last).trim()) != null) return null
        }

        val debit = values["ps"] ?: return null
        val balance = values["sd"] ?: return null
        if (!vnd.containsMatchIn(debit) && !vnd.containsMatchIn(balance)) return null
        val details = values["nd"] ?: return null
        if (!transferPurpose.containsMatchIn(details)) return null
        val reference = values["so gd"]?.takeIf(bankReference::matches) ?: return null
        val number = outgoing.matchEntire(debit)?.groupValues?.get(1) ?: return null
        val integer = if (number.endsWith(".00") || number.endsWith(",00")) number.dropLast(3) else number
        if (!integer.all { it in '0'..'9' } && !thousands.matches(integer)) return null
        val amount = integer.filter { it in '0'..'9' }.toLongOrNull()?.takeIf { it > 0 } ?: return null
        return TpBankTransfer(amount, reference)
    }

    private fun normalize(value: String): String = Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("""\p{M}"""), "").replace('đ', 'd')
        .replace('\u00a0', ' ').replace('\u202f', ' ')
}
