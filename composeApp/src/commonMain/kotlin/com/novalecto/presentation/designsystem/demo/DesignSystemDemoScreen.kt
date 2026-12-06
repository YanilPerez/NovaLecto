package com.novalecto.presentation.designsystem.demo

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.novalecto.presentation.designsystem.components.NovaLectoAccentTile
import com.novalecto.presentation.designsystem.components.NovaLectoBottomBar
import com.novalecto.presentation.designsystem.components.NovaLectoElevatedCard
import com.novalecto.presentation.designsystem.components.NovaLectoEmptyState
import com.novalecto.presentation.designsystem.components.NovaLectoErrorState
import com.novalecto.presentation.designsystem.components.NovaLectoFilterChip
import com.novalecto.presentation.designsystem.components.NovaLectoHeroBanner
import com.novalecto.presentation.designsystem.components.NovaLectoIconButton
import com.novalecto.presentation.designsystem.components.NovaLectoLoadingState
import com.novalecto.presentation.designsystem.components.NovaLectoNavItem
import com.novalecto.presentation.designsystem.components.NovaLectoOutlinedButton
import com.novalecto.presentation.designsystem.components.NovaLectoPrimaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoSearchField
import com.novalecto.presentation.designsystem.components.NovaLectoSecondaryButton
import com.novalecto.presentation.designsystem.components.NovaLectoTextField
import com.novalecto.presentation.designsystem.components.NovaLectoTintedPanel
import com.novalecto.presentation.designsystem.components.NovaLectoTopBar
import com.novalecto.presentation.designsystem.icons.NovaLectoIcons
import com.novalecto.presentation.designsystem.illustrations.AdventureCompassIllustration
import com.novalecto.presentation.designsystem.illustrations.LanternErrorIllustration
import com.novalecto.presentation.designsystem.illustrations.MagicBookIllustration
import com.novalecto.presentation.theme.NovaLectoPalette
import com.novalecto.presentation.theme.NovaLectoThemeTokens

private enum class DemoSection(val label: String, val icon: ImageVector) {
    IDENTITY("Identidad", NovaLectoIcons.Palette),
    CONTROLS("Botones y Campos", NovaLectoIcons.Sparkles),
    SURFACES("Superficies", NovaLectoIcons.Library),
    STATES("Estados", NovaLectoIcons.Missions),
}

private enum class DemoUiStateType(val label: String) {
    LOADING("Cargando"),
    EMPTY("Vacío"),
    ERROR("Error"),
}

/**
 * Pantalla interactiva de demostración del sistema visual de NovaLecto.
 * Permite probar la identidad visual y los componentes sin implementar lógica de negocio real.
 */
@Composable
fun DesignSystemDemoScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember { mutableStateOf(DemoSection.IDENTITY) }
    var selectedNavId by remember { mutableStateOf("home") }

    val navItems = remember {
        listOf(
            NovaLectoNavItem("home", "Inicio", NovaLectoIcons.Home),
            NovaLectoNavItem("library", "Biblioteca", NovaLectoIcons.Library),
            NovaLectoNavItem("missions", "Misiones", NovaLectoIcons.Missions),
            NovaLectoNavItem("achievements", "Logros", NovaLectoIcons.Achievements),
            NovaLectoNavItem("profile", "Perfil", NovaLectoIcons.Profile),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NovaLectoTopBar(
                title = "Sistema visual",
                subtitle = "Demostración de identidad • NovaLecto",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            NovaLectoBottomBar(
                items = navItems,
                selectedItemId = selectedNavId,
                onItemSelected = { selectedNavId = it.id },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            NovaLectoTintedPanel(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Text(
                    text = "Vista de prueba visual (pestaña inferior activa: ${
                        navItems.first { it.id == selectedNavId }.label
                    })",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DemoSection.entries.forEach { section ->
                    NovaLectoFilterChip(
                        label = section.label,
                        selected = selectedSection == section,
                        onClick = { selectedSection = section },
                        leadingIcon = section.icon,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = selectedSection,
                label = "demoSectionTransition",
            ) { section ->
                when (section) {
                    DemoSection.IDENTITY -> IdentitySection()
                    DemoSection.CONTROLS -> ControlsSection()
                    DemoSection.SURFACES -> SurfacesSection()
                    DemoSection.STATES -> StatesSection()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun IdentitySection() {
    val spacing = NovaLectoThemeTokens.spacing
    val extended = NovaLectoThemeTokens.colors

    Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        SectionHeader(
            title = "Paleta de colores",
            subtitle = "Tonos inspirados en una biblioteca nocturna cálida, legible y aventurera.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ColorSwatchCard("Zafiro", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            ColorSwatchCard("Esmeralda", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            ColorSwatchCard("Ámbar", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            ColorSwatchCard("Mágico", extended.magicViolet, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ColorSwatchCard("Pergamino", NovaLectoPalette.ParchmentBackground, Modifier.weight(1f), darkText = true)
            ColorSwatchCard("Cálido", NovaLectoPalette.ParchmentWarm, Modifier.weight(1f), darkText = true)
            ColorSwatchCard("Tinta", NovaLectoPalette.InkPrimary, Modifier.weight(1f))
            ColorSwatchCard("Coral", MaterialTheme.colorScheme.error, Modifier.weight(1f))
        }

        SectionHeader(
            title = "Tipografía legible",
            subtitle = "Escala espaciada para lectores desde los 8 años.",
        )

        NovaLectoTintedPanel {
            Text("Display • NovaLecto", style = MaterialTheme.typography.displaySmall)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Headline • La aventura de leer", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Title • Capítulos e historias locales", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Body • Texto claro con interlineado cómodo para leer sin cansar la vista.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("Label • Acción táctil de 15 sp", style = MaterialTheme.typography.labelLarge)
        }

        SectionHeader(
            title = "Iconografía e ilustraciones",
            subtitle = "Trazos redondeados consistentes y gráficos vectoriales temáticos.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf(
                NovaLectoIcons.Home,
                NovaLectoIcons.Library,
                NovaLectoIcons.Missions,
                NovaLectoIcons.Achievements,
                NovaLectoIcons.Bookmark,
                NovaLectoIcons.Star,
                NovaLectoIcons.Sparkles,
            ).forEach { icon ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MagicBookIllustration(size = 96.dp)
            AdventureCompassIllustration(size = 92.dp)
            LanternErrorIllustration(size = 92.dp)
        }
    }
}

@Composable
private fun ControlsSection() {
    var searchQuery by remember { mutableStateOf("") }
    var textValue by remember { mutableStateOf("") }
    var simulateError by remember { mutableStateOf(false) }
    var simulateLoading by remember { mutableStateOf(false) }
    var selectedGenreChip by remember { mutableStateOf("Aventura") }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SectionHeader(
            title = "Botones cómodos y táctiles",
            subtitle = "Altura mínima de 52 dp con animación sutil al pulsar.",
        )

        NovaLectoPrimaryButton(
            text = if (simulateLoading) "Cargando muestra..." else "Botón principal (pulsar para probar)",
            onClick = { simulateLoading = !simulateLoading },
            leadingIcon = NovaLectoIcons.Sparkles,
            isLoading = simulateLoading,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NovaLectoSecondaryButton(
                text = "Secundario",
                onClick = {},
                leadingIcon = NovaLectoIcons.Missions,
                modifier = Modifier.weight(1f),
            )
            NovaLectoOutlinedButton(
                text = "Alternativo",
                onClick = {},
                leadingIcon = NovaLectoIcons.Bookmark,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NovaLectoIconButton(
                icon = NovaLectoIcons.Search,
                contentDescription = "Buscar",
                onClick = {},
            )
            listOf("Aventura", "Fantasía", "Ciencia").forEach { chip ->
                NovaLectoFilterChip(
                    label = chip,
                    selected = selectedGenreChip == chip,
                    onClick = { selectedGenreChip = chip },
                )
            }
        }

        SectionHeader(
            title = "Campos de texto y búsqueda",
            subtitle = "Esquinas amplias y validación amigable.",
        )

        NovaLectoSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Buscar historia o palabra mágica...",
        )

        NovaLectoTextField(
            value = textValue,
            onValueChange = { textValue = it },
            label = "Nombre de prueba",
            placeholder = "Escribe aquí para probar...",
            leadingIcon = NovaLectoIcons.Profile,
            supportingText = "Ejemplo de texto de ayuda claro y legible.",
            errorMessage = if (simulateError) "Ejemplo de mensaje de error amigable." else null,
        )

        NovaLectoOutlinedButton(
            text = if (simulateError) "Ocultar error de ejemplo" else "Simular error en campo",
            onClick = { simulateError = !simulateError },
            leadingIcon = NovaLectoIcons.Warning,
        )
    }
}

@Composable
private fun SurfacesSection() {
    val extended = NovaLectoThemeTokens.colors

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SectionHeader(
            title = "Variedad de contenedores",
            subtitle = "Jerarquía visual variada para evitar pantallas monótonas de tarjetas repetidas.",
        )

        NovaLectoHeroBanner(
            title = "Banner protagonista",
            subtitle = "Combina degradado nocturno, insignia y una ilustración integrada.",
            badgeText = "Destacado visual",
            trailingContent = { MagicBookIllustration(size = 86.dp) },
        )

        NovaLectoTintedPanel(
            containerColor = extended.starGoldSoft,
        ) {
            Text(
                text = "Panel tintado sin sombra",
                style = MaterialTheme.typography.titleMedium,
                color = NovaLectoPalette.StarlightDark,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Útil para consejos rápidos, metas o notas sin recargar la vista con bordes.",
                style = MaterialTheme.typography.bodyMedium,
                color = NovaLectoPalette.StarlightDark,
            )
        }

        NovaLectoElevatedCard(onClick = {}) {
            Text(
                text = "Tarjeta elevada interactiva",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Superficie blanca con borde pergamino suave y escala sutil al tocar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        NovaLectoAccentTile(
            title = "Bloque de acceso con insignia",
            subtitle = "Ideal para entradas rápidas o categorías sin saturar",
            icon = NovaLectoIcons.Achievements,
            accentColor = extended.magicViolet,
            accentContainerColor = extended.magicVioletSoft,
            onClick = {},
        )
    }
}

@Composable
private fun StatesSection() {
    var activeState by remember { mutableStateOf(DemoUiStateType.LOADING) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            title = "Estados visuales",
            subtitle = "Selecciona un estado para comprobar carga, contenido vacío o error amigable.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DemoUiStateType.entries.forEach { stateType ->
                NovaLectoFilterChip(
                    label = stateType.label,
                    selected = activeState == stateType,
                    onClick = { activeState = stateType },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        NovaLectoTintedPanel(
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            AnimatedContent(
                targetState = activeState,
                label = "stateDemoTransition",
            ) { state ->
                when (state) {
                    DemoUiStateType.LOADING -> NovaLectoLoadingState(
                        message = "Cargando ejemplo visual...",
                    )

                    DemoUiStateType.EMPTY -> NovaLectoEmptyState(
                        title = "Todavía no hay historias aquí",
                        description = "Cuando agregues lecturas en próximas fases aparecerán en este espacio.",
                        actionLabel = "Explorar ejemplo",
                        onActionClick = { activeState = DemoUiStateType.LOADING },
                    )

                    DemoUiStateType.ERROR -> NovaLectoErrorState(
                        title = "El farolito necesita un respiro",
                        description = "Así lucirá un aviso tranquilo cuando algo requiera reintentar.",
                        onRetryClick = { activeState = DemoUiStateType.LOADING },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ColorSwatchCard(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
    darkText: Boolean = false,
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .border(1.dp, NovaLectoThemeTokens.colors.borderSoft, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = color,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = if (darkText) NovaLectoPalette.InkPrimary else Color.White,
            )
        }
    }
}
