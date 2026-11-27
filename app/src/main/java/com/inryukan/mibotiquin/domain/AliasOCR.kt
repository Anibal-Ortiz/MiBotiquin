package com.inryukan.mibotiquin.domain

/**
 * Self-authored aliases for OCR spellings that cannot be matched literally
 * against the dictionary ("LOSARTANHIDR0C", "BISOPRIL", ...). They are checked
 * before the generic dictionary match so a combination drug is not truncated
 * to its base ingredient.
 */
object AliasOCR {

    private val alias: List<Pair<Regex, EntradaDiccionarioTexto>> = listOf(
        Regex("""\blosartan\s*hidr[o0]c""") to EntradaDiccionarioTexto(
            "Losartán/Hidroclorotiazida",
            "Losartán/Hidroclorotiazida",
            listOf("50 mg/12,5 mg x 30 comprimidos", "100 mg/25 mg x 30 comprimidos")
        ),
        Regex("""\benalapril\s*hidr[o0]c""") to EntradaDiccionarioTexto(
            "Enalapril/Hidroclorotiazida",
            "Enalapril/Hidroclorotiazida",
            listOf("10 mg/25 mg x 30 comprimidos")
        ),
        Regex("""\bbisopril\b""") to EntradaDiccionarioTexto(
            "Bisopril",
            "Bisoprolol",
            listOf("5 mg x 30 comprimidos", "10 mg x 30 comprimidos")
        )
    )

    fun detectar(lineaNormalizada: String): EntradaDiccionarioTexto? =
        alias.firstNotNullOfOrNull { (patron, entrada) ->
            entrada.takeIf { patron.containsMatchIn(lineaNormalizada) }
        }
}
