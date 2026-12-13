package ir.atillai.avaledger.parse

import java.math.BigInteger

enum class Intent { INCOME, EXPENSE }
data class ParsedCommand(val amountToman: BigInteger, val intent: Intent,
                         val category: String, val intentFa: String)

/** Mirror of core/avaledger_core/parser.py — keep rules in sync.
 *  Ambiguous or malformed amounts return null; never guess. */
object PersianCommandParser {
    private val ones = mapOf("صفر" to 0,"یک" to 1,"دو" to 2,"سه" to 3,"چهار" to 4,
        "پنج" to 5,"شش" to 6,"هفت" to 7,"هشت" to 8,"نه" to 9,"ده" to 10,
        "یازده" to 11,"دوازده" to 12,"سیزده" to 13,"چهارده" to 14,"پانزده" to 15,
        "شانزده" to 16,"هفده" to 17,"هجده" to 18,"نوزده" to 19)
    private val tens = mapOf("بیست" to 20,"سی" to 30,"چهل" to 40,"پنجاه" to 50,
        "شصت" to 60,"هفتاد" to 70,"هشتاد" to 80,"نود" to 90)
    private val hundreds = mapOf("صد" to 100,"دویست" to 200,"سیصد" to 300,
        "چهارصد" to 400,"پانصد" to 500,"ششصد" to 600,"هفتصد" to 700,
        "هشتصد" to 800,"نهصد" to 900)
    private val scales = mapOf("هزار" to 1_000L,"میلیون" to 1_000_000L,"میلیارد" to 1_000_000_000L)
    private val incomeWords = listOf("حقوق","درآمد","گرفتم","دریافت","فروش","واریز")
    private val expenseWords = listOf("هزینه","خریدم","پرداخت","خرج","دادم","اجاره","قبض")

    fun parse(raw: String): ParsedCommand? {
        val text = raw.replace('ي','ی').replace('ك','ک').replace("\u200c"," ").trim()
        val amount = parseAmount(text) ?: return null
        val intent = when {
            incomeWords.any { text.contains(it) } -> Intent.INCOME
            expenseWords.any { text.contains(it) } -> Intent.EXPENSE
            else -> return null
        }
        val category = when {
            listOf("ناهار","غذا","رستوران").any { text.contains(it) } -> "غذا"
            listOf("اجاره").any { text.contains(it) } -> "اجاره"
            listOf("حقوق").any { text.contains(it) } -> "حقوق"
            listOf("قبض","برق","آب","گاز").any { text.contains(it) } -> "قبض"
            listOf("تاکسی","بنزین","مترو").any { text.contains(it) } -> "حمل‌ونقل"
            else -> "متفرقه"
        }
        return ParsedCommand(amount, intent, category,
            if (intent == Intent.INCOME) "درآمد" else "هزینه")
    }

    private fun parseAmount(text: String): BigInteger? {
        // Digit form: ۵۰۰۰۰ / 50,000 / 50000 تومان
        val digitMatch = Regex("[0-9۰-۹٠-٩][0-9۰-۹٠-٩,٬]*").find(text)
        if (digitMatch != null) {
            val normalized = digitMatch.value.map { c ->
                when (c) { in '۰'..'۹' -> '0' + (c - '۰'); in '٠'..'٩' -> '0' + (c - '٠'); else -> c }
            }.joinToString("").replace(",","").replace("٬","")
            if (normalized.isNotEmpty()) return BigInteger(normalized)
        }
        // Word form with scales; repeated scale = ambiguous -> null
        var total = 0L; var current = 0L; val seenScales = mutableSetOf<String>()
        var found = false
        for (token in text.split(Regex("\\s+"))) {
            when {
                token in ones -> { current += ones[token]!!; found = true }
                token in tens -> { current += tens[token]!!; found = true }
                token in hundreds -> { current += hundreds[token]!!; found = true }
                token in scales -> {
                    if (!seenScales.add(token)) return null
                    total += (if (current == 0L) 1 else current) * scales[token]!!
                    current = 0; found = true
                }
            }
        }
        val value = total + current
        return if (found && value > 0) BigInteger.valueOf(value) else null
    }
}
