package com.rpuretigh.doctorwhoguide.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rpuretigh.doctorwhoguide.R
import com.rpuretigh.doctorwhoguide.model.FilterCategory
import com.rpuretigh.doctorwhoguide.model.StoryCriteria
import com.rpuretigh.doctorwhoguide.model.StoryFlag
import com.rpuretigh.doctorwhoguide.model.StoryLibrary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    library: StoryLibrary,
    criteria: StoryCriteria,
    onChange: (StoryCriteria) -> Unit,
    hiddenFlags: Set<StoryFlag>,
    resultCount: Int,
    onDismiss: () -> Unit,
) {
    val sheet = rememberBottomSheetState(SheetValue.Hidden)
    val scope = rememberCoroutineScope()
    var category by rememberSaveable { mutableStateOf<FilterCategory?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = GuideColors.Card) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                if (category == null) {
                    TextButton(
                        onClick = { onChange(criteria.withoutFilters()) },
                        enabled = criteria.filterCount > 0,
                    ) { Text("Reset") }
                } else {
                    IconButton(onClick = { category = null }) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = "Back to filters")
                    }
                }
            }
            Text(
                category?.label ?: "Filters",
                Modifier.weight(1.4f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                Button(onClick = { scope.launch { sheet.hide() }.invokeOnCompletion { onDismiss() } }) {
                    Text("Show $resultCount", maxLines = 1)
                }
            }
        }
        when (val open = category) {
            null -> Categories(criteria, onChange, hiddenFlags, onOpen = { category = it })
            else -> {
                BackHandler { category = null }
                Values(open, library, criteria, onChange)
            }
        }
    }
}

@Composable
private fun Categories(
    criteria: StoryCriteria,
    onChange: (StoryCriteria) -> Unit,
    hiddenFlags: Set<StoryFlag>,
    onOpen: (FilterCategory) -> Unit,
) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        for (flag in StoryFlag.entries - hiddenFlags) {
            val isOn = flag in criteria.flags
            SheetRow(flag.label, Modifier.toggleable(isOn, role = Role.Switch) { onChange(criteria.toggle(flag)) }) {
                Switch(checked = isOn, onCheckedChange = null)
            }
        }
        Text(
            "Filter by",
            Modifier.padding(start = 24.dp, top = 14.dp, bottom = 4.dp),
            color = GuideColors.Secondary,
            style = MaterialTheme.typography.titleSmall,
        )
        for (category in FilterCategory.entries) {
            SheetRow(category.label, Modifier.clickable { onOpen(category) }) {
                criteria.selections[category]?.let { Text("${it.size}", color = GuideColors.Yellow) }
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = GuideColors.Secondary)
            }
        }
    }
}

@Composable
private fun Values(
    category: FilterCategory,
    library: StoryLibrary,
    criteria: StoryCriteria,
    onChange: (StoryCriteria) -> Unit,
) {
    val values = remember(library, category) { library.values(category) }
    var text by rememberSaveable { mutableStateOf("") }

    // Long lists, such as writers, get their own search field.
    if (values.size > 12) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
            placeholder = { Text("Search ${category.label.lowercase()}s") },
            singleLine = true,
        )
    }
    LazyColumn {
        items(values.filter { category.labelFor(it).contains(text.trim(), ignoreCase = true) }, key = { it }) { value ->
            val isChosen = value in criteria.selections[category].orEmpty()
            SheetRow(
                category.labelFor(value),
                Modifier.selectable(isChosen, role = Role.Checkbox) { onChange(criteria.toggle(value, category)) },
            ) {
                if (isChosen) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = GuideColors.Blue)
                }
            }
        }
    }
}

@Composable
private fun SheetRow(label: String, modifier: Modifier, trailing: @Composable () -> Unit) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        trailing()
    }
}
