package com.nuvio.app.features.discovery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.Chip
import com.nuvio.app.core.ui.NuvioModalBottomSheet
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.dismissNuvioBottomSheet
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** Arrows move one year. The year itself opens the picker by decades. */
@Composable
internal fun YearStepper(year: Int, years: IntRange, onYearChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val tokens = MaterialTheme.nuvio
    var isPicking by rememberSaveable { mutableStateOf(false) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onYearChange(year - 1) }, enabled = year > years.first) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(Res.string.discovery_previous_year),
                tint = if (year > years.first) tokens.colors.textPrimary else tokens.colors.textDisabled,
            )
        }
        Box(
            modifier = Modifier
                .clip(tokens.shapes.compactCard)
                .clickable(
                    onClickLabel = stringResource(Res.string.discovery_choose_year),
                    role = Role.Button,
                ) { isPicking = true }
                .defaultMinSize(minWidth = NuvioTokens.Space.s56, minHeight = NuvioTokens.Space.s48),
            contentAlignment = Alignment.Center,
        ) {
            Text(year.toString(), style = MaterialTheme.typography.titleMedium, color = tokens.colors.textPrimary)
        }
        IconButton(onClick = { onYearChange(year + 1) }, enabled = year < years.last) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(Res.string.discovery_next_year),
                tint = if (year < years.last) tokens.colors.textPrimary else tokens.colors.textDisabled,
            )
        }
    }
    if (isPicking) {
        YearPickerSheet(year, years, onDismiss = { isPicking = false }, onPick = onYearChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YearPickerSheet(year: Int, years: IntRange, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val dismiss: () -> Unit = { scope.launch { dismissNuvioBottomSheet(sheetState, onDismiss) } }
    NuvioModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, scrollContent = false) {
        YearGrid(
            year = year,
            years = years,
            onPick = {
                onPick(it)
                dismiss()
            },
            modifier = Modifier.heightIn(max = 480.dp),
        )
    }
}

@Composable
internal fun YearGrid(year: Int, years: IntRange, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val decades = remember(years) { decadesOf(years) }
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = remember {
            decades.takeWhile { year !in it.years }.sumOf { it.years.size + 1 }
        },
    )
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 72.dp),
        state = gridState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = NuvioTokens.Space.s16,
            end = NuvioTokens.Space.s16,
            bottom = nuvioSafeBottomPadding(NuvioTokens.Space.s16),
        ),
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
        verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
    ) {
        decades.forEach { decade ->
            item(key = "decade:${decade.firstYear}", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "${decade.firstYear}–${decade.firstYear + 9}",
                    modifier = Modifier.padding(top = NuvioTokens.Space.s12).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.nuvio.colors.textMuted,
                )
            }
            items(decade.years, key = { it }) { option ->
                Chip(label = option.toString(), selected = option == year, onClick = { onPick(option) })
            }
        }
    }
}
