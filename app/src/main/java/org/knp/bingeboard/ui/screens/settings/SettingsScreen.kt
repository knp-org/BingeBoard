package org.knp.bingeboard.ui.screens.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.knp.bingeboard.data.model.LocaleOption
import org.knp.bingeboard.ui.components.AppHeader
import org.knp.liquidglass.components.GlassCard
import org.knp.liquidglass.components.GlassListItem
import org.knp.liquidglass.components.GlassSwitchRow
import org.knp.liquidglass.components.GlassTextField
import org.knp.liquidglass.icons.GlassIcon
import org.knp.liquidglass.icons.GlassIcons

// ── Settings Screen ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val region by viewModel.region.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val timezone by viewModel.timezone.collectAsStateWithLifecycle()
    val tvdbApiKey by viewModel.tvdbApiKey.collectAsStateWithLifecycle()
    val useTvdb by viewModel.useTvdb.collectAsStateWithLifecycle()

    // Locale options loaded from JSON assets
    val regionOptions = viewModel.localeOptionsProvider.regions
    val languageOptions = viewModel.localeOptionsProvider.languages
    val timezoneOptions = viewModel.localeOptionsProvider.timezones

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
        ) {
            AppHeader(title = "Settings", showActions = false)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // ── Region & Locale Section ───────────────────────────
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Region & Locale",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Controls which region's popular, airing today, and upcoming content is shown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        SettingsDropdown(
                            label = "Region",
                            icon = GlassIcons.Globe,
                            selectedValue = region,
                            options = regionOptions,
                            onOptionSelected = { viewModel.updateRegion(it) }
                        )

                        SettingsDropdown(
                            label = "Language",
                            icon = GlassIcons.Language,
                            selectedValue = language,
                            options = languageOptions,
                            onOptionSelected = { viewModel.updateLanguage(it) }
                        )

                        SettingsDropdown(
                            label = "Timezone",
                            icon = GlassIcons.Schedule,
                            selectedValue = timezone,
                            options = timezoneOptions,
                            onOptionSelected = { viewModel.updateTimezone(it) }
                        )
                    }
                }

                // ── API Integration Section ────────────────────────────
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "API Integrations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Customize the data sources used to fetch TV shows.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        GlassSwitchRow(
                            checked = useTvdb,
                            onCheckedChange = { viewModel.updateUseTvdb(it) },
                            label = "Use TVDB API",
                            supportingText = "If enabled, TVDB will be used instead of TVMaze for searches and TV show details."
                        )

                        if (useTvdb) {
                            GlassTextField(
                                value = tvdbApiKey,
                                onValueChange = { viewModel.updateTvdbApiKey(it) },
                                label = "TVDB API Key v4",
                                placeholder = "Enter your TVDB API Key",
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = {
                                    GlassIcon(
                                        imageVector = GlassIcons.Key,
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                }

                // Bottom spacing for nav bar
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

// ── Reusable Dropdown Component (reads from LocaleOption) ───────

@Composable
private fun SettingsDropdown(
    label: String,
    icon: ImageVector,
    selectedValue: String,
    options: List<LocaleOption>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displayName = options.find { it.code == selectedValue }?.name ?: selectedValue

    Column {
        GlassListItem(
            headline = displayName,
            supportingText = label,
            onClick = { expanded = true },
            leadingContent = {
                GlassIcon(
                    imageVector = icon,
                    contentDescription = null,
                    size = 20.dp
                )
            },
            trailingContent = {
                GlassIcon(
                    imageVector = GlassIcons.ArrowDropDown,
                    contentDescription = "Expand"
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = option.name)
                            if (option.code == selectedValue) {
                                GlassIcon(
                                    imageVector = GlassIcons.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onOptionSelected(option.code)
                        expanded = false
                    }
                )
            }
        }
    }
}
