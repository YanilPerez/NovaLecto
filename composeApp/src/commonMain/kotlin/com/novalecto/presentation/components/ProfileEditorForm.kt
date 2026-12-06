package com.novalecto.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novalecto.domain.model.Avatar
import com.novalecto.presentation.designsystem.components.NovaLectoFilterChip
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoTextField
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons

/**
 * Formulario reutilizable de perfil infantil (apodo, edad y avatar), sin datos personales.
 */
@Composable
fun ProfileEditorForm(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    age: Int,
    onAgeChange: (Int) -> Unit,
    avatars: List<Avatar>,
    selectedAvatarId: Long?,
    onAvatarSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NovaLectoTextField(
            value = nickname,
            onValueChange = { onNicknameChange(it.take(24)) },
            label = "Apodo del niño o niña",
            placeholder = "Ej. Sofi, Mateo...",
            leadingIcon = NovaLectoIcons.Profile,
            supportingText = "Solo un apodo. No pedimos correo ni teléfono.",
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Edad: $age años",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NovaLectoOutlinedButton(
                    text = "-1",
                    onClick = { if (age > 5) onAgeChange(age - 1) },
                )
                listOf(8, 10, 12).forEach { quickAge ->
                    NovaLectoFilterChip(
                        label = "$quickAge",
                        selected = age == quickAge,
                        onClick = { onAgeChange(quickAge) },
                        modifier = Modifier.weight(1f),
                    )
                }
                NovaLectoOutlinedButton(
                    text = "+1",
                    onClick = { if (age < 18) onAgeChange(age + 1) },
                )
            }
            Text(
                text = "Recomendada desde 8 años en adelante.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Elige un avatar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            avatars.chunked(3).forEach { rowAvatars ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowAvatars.forEach { avatar ->
                        AvatarOptionCard(
                            avatar = avatar,
                            selected = avatar.id == selectedAvatarId,
                            onClick = { onAvatarSelected(avatar.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - rowAvatars.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
