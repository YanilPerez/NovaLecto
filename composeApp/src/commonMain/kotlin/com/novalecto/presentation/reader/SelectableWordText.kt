package com.novalecto.presentation.reader

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.novalecto.presentation.theme.NovaLectoPalette

/**
 * Renderiza un párrafo fluido adaptable al ancho de pantalla y tamaño de letra,
 * permitiendo tocar cualquier palabra para consultarla en el diccionario local.
 */
@Composable
fun InteractiveReadingParagraph(
    text: String,
    fontSizeSp: Int,
    selectedRange: IntRange?,
    onWordTapped: (word: String, range: IntRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    var layoutResult by remember(text, fontSizeSp) { mutableStateOf<TextLayoutResult?>(null) }

    val annotatedText = remember(text, selectedRange) {
        buildAnnotatedString {
            append(text)
            if (selectedRange != null &&
                selectedRange.first >= 0 &&
                selectedRange.last < text.length &&
                selectedRange.first <= selectedRange.last
            ) {
                addStyle(
                    style = SpanStyle(
                        background = NovaLectoPalette.StarlightSoft,
                        color = NovaLectoPalette.InkPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    start = selectedRange.first,
                    end = selectedRange.last + 1,
                )
            }
        }
    }

    Text(
        text = annotatedText,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.6f).sp,
            color = NovaLectoPalette.InkPrimary,
        ),
        onTextLayout = { layoutResult = it },
        modifier = modifier.pointerInput(text) {
            detectTapGestures { tapOffset ->
                val result = layoutResult ?: return@detectTapGestures
                val offset = result.getOffsetForPosition(tapOffset)
                extractWordAt(text, offset)?.let { (word, range) ->
                    onWordTapped(word, range)
                }
            }
        },
    )
}

internal fun extractWordAt(text: String, rawOffset: Int): Pair<String, IntRange>? {
    if (text.isEmpty()) return null
    var index = rawOffset.coerceIn(0, text.lastIndex)
    if (!text[index].isLetter()) {
        index = when {
            index > 0 && text[index - 1].isLetter() -> index - 1
            index < text.lastIndex && text[index + 1].isLetter() -> index + 1
            else -> return null
        }
    }

    var start = index
    while (start > 0 && text[start - 1].isLetter()) {
        start--
    }
    var end = index
    while (end < text.lastIndex && text[end + 1].isLetter()) {
        end++
    }
    val word = text.substring(start, end + 1)
    return if (word.isNotBlank()) word to (start..end) else null
}
