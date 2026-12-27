package pk.edu.mnsuam.yaadflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.yaadflow.model.CardState
import pk.edu.mnsuam.yaadflow.model.Deck
import pk.edu.mnsuam.yaadflow.model.Flashcard
import pk.edu.mnsuam.yaadflow.model.StudyMode
import pk.edu.mnsuam.yaadflow.ui.components.YaadIcons
import pk.edu.mnsuam.yaadflow.ui.theme.LocalYaadColors
import pk.edu.mnsuam.yaadflow.ui.theme.parseHexColor
import pk.edu.mnsuam.yaadflow.ui.viewmodel.YaadFlowUiState

@Composable
fun DecksScreen(
    state: YaadFlowUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onOpenDeck: (Long?) -> Unit,
    onStartStudy: (deckId: Long?, title: String?, mode: StudyMode, savedOnly: Boolean) -> Unit,
    onCreateDeck: (title: String, titleUr: String, subtitle: String, accentHex: String) -> Unit,
    onDeleteDeck: (Long) -> Unit,
    onAddCard: (deckId: Long, front: String, frontUr: String, back: String, backUr: String, example: String, phonetic: String, cloze: String, tags: String) -> Unit,
    onDeleteCard: (Long) -> Unit,
    onToggleBookmark: (Flashcard) -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDeck = state.decks.firstOrNull { it.id == state.selectedDeckDetailId }
    if (selectedDeck != null) {
        DeckDetailView(
            deck = selectedDeck,
            cards = state.allCards.filter { it.deckId == selectedDeck.id },
            isUrdu = state.isUrduUi,
            onBack = { onOpenDeck(null) },
            onStudy = { mode -> onStartStudy(selectedDeck.id, selectedDeck.title, mode, false) },
            onAddCard = onAddCard,
            onDeleteCard = onDeleteCard,
            onDeleteDeck = { onDeleteDeck(selectedDeck.id) },
            onToggleBookmark = onToggleBookmark,
            modifier = modifier
        )
        return
    }

    val yaad = LocalYaadColors.current
    val ur = state.isUrduUi
    var showNewDeckDialog by remember { mutableStateOf(false) }
    val filters = listOf("All", "NSCT", "Due", "Saved", "Built-in", "Custom")
    val q = state.searchQuery.trim().lowercase()

    val filteredDecks = state.decks.filter { deck ->
        val matchesQuery = q.isBlank() ||
            deck.title.lowercase().contains(q) ||
            deck.titleUr.lowercase().contains(q) ||
            deck.subtitle.lowercase().contains(q)
        val matchesFilter = when (state.deckFilter) {
            "NSCT" -> deck.title.startsWith("NSCT")
            "Due" -> deck.dueCards > 0
            "Saved" -> state.allCards.any { it.deckId == deck.id && it.isSaved }
            "Built-in" -> deck.isBuiltIn
            "Custom" -> !deck.isBuiltIn
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (ur) "لائبریری" else "Deck Library",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.decks.size} decks • ${state.allCards.size} total flashcards",
                            style = MaterialTheme.typography.bodyMedium,
                            color = yaad.mutedText
                        )
                    }
                    IconButton(onClick = onExportJson) {
                        Icon(YaadIcons.Share, contentDescription = "Export JSON backup", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    leadingIcon = { Icon(YaadIcons.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text(if (ur) "ڈیک یا موضوع تلاش کریں..." else "Search decks or topics...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { f ->
                        FilterChip(
                            selected = state.deckFilter == f,
                            onClick = { onFilterChange(f) },
                            label = { Text(f) }
                        )
                    }
                }
            }

            if (filteredDecks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = yaad.cardElevated,
                        border = BorderStroke(1.dp, yaad.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No matching decks", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("Try clearing filters or create a custom deck with +.", style = MaterialTheme.typography.bodyMedium, color = yaad.mutedText)
                        }
                    }
                }
            } else {
                items(filteredDecks, key = { it.id }) { deck ->
                    DeckSummaryRow(
                        deck = deck,
                        isUrdu = ur,
                        onStudy = { onStartStudy(deck.id, deck.title, StudyMode.FLIP, false) },
                        onOpen = { onOpenDeck(deck.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showNewDeckDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            Icon(YaadIcons.Plus, contentDescription = "Create new deck")
        }
    }

    if (showNewDeckDialog) {
        CreateDeckDialog(
            onDismiss = { showNewDeckDialog = false },
            onCreate = { t, tUr, sub, color ->
                onCreateDeck(t, tUr, sub, color)
                showNewDeckDialog = false
            }
        )
    }
}

@Composable
private fun DeckDetailView(
    deck: Deck,
    cards: List<Flashcard>,
    isUrdu: Boolean,
    onBack: () -> Unit,
    onStudy: (StudyMode) -> Unit,
    onAddCard: (deckId: Long, front: String, frontUr: String, back: String, backUr: String, example: String, phonetic: String, cloze: String, tags: String) -> Unit,
    onDeleteCard: (Long) -> Unit,
    onDeleteDeck: () -> Unit,
    onToggleBookmark: (Flashcard) -> Unit,
    modifier: Modifier = Modifier
) {
    val yaad = LocalYaadColors.current
    val accent = parseHexColor(deck.accentHex)
    var showAddCard by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, top = 8.dp, end = 18.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(YaadIcons.Back, contentDescription = "Back to library")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu && deck.titleUr.isNotBlank()) deck.titleUr else deck.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${cards.size} cards • ${deck.dueCards} due • ${deck.masteredCards} mastered",
                            style = MaterialTheme.typography.bodyMedium,
                            color = yaad.mutedText
                        )
                    }
                    if (!deck.isBuiltIn) {
                        IconButton(onClick = onDeleteDeck) {
                            Icon(YaadIcons.Trash, contentDescription = "Delete deck", tint = yaad.againFg)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStudy(StudyMode.FLIP) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(YaadIcons.Play, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Study Flip")
                    }
                    OutlinedButton(
                        onClick = { onStudy(StudyMode.CLOZE) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cloze")
                    }
                    OutlinedButton(
                        onClick = { onStudy(StudyMode.QUIZ) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Quiz")
                    }
                }
            }

            items(cards, key = { it.id }) { card ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = yaad.cardElevated,
                    border = BorderStroke(1.dp, yaad.subtleBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = card.front,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onToggleBookmark(card) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = if (card.isSaved) YaadIcons.BookmarkFilled else YaadIcons.BookmarkOutline,
                                    contentDescription = "Save",
                                    tint = if (card.isSaved) yaad.streakAmber else yaad.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteCard(card.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(YaadIcons.Trash, contentDescription = "Delete card", tint = yaad.mutedText, modifier = Modifier.size(17.dp))
                            }
                        }
                        if (card.frontUr.isNotBlank()) {
                            Text(
                                text = card.frontUr,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
                                color = accent
                            )
                        }
                        Text(
                            text = card.back,
                            style = MaterialTheme.typography.bodyMedium,
                            color = yaad.mutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val badge = if (card.state == CardState.NEW) "NEW" else "S=${String.format("%.1f", card.stability)}d · D=${String.format("%.1f", card.difficulty)}"
                            Text(badge, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.SemiBold)
                            Text("Reps: ${card.reps} · Lapses: ${card.lapses}", style = MaterialTheme.typography.labelMedium, color = yaad.mutedText)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddCard = true },
            containerColor = accent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            Icon(YaadIcons.Plus, contentDescription = "Add card")
        }
    }

    if (showAddCard) {
        AddCardDialog(
            onDismiss = { showAddCard = false },
            onSave = { f, fUr, b, bUr, ex, ph, cl, tags ->
                onAddCard(deck.id, f, fUr, b, bUr, ex, ph, cl, tags)
                showAddCard = false
            }
        )
    }
}

@Composable
private fun CreateDeckDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var titleUr by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    val swatches = listOf("#0F6A6B", "#2563EB", "#D97706", "#7C3AED", "#C83E37")
    var selectedHex by remember { mutableStateOf(swatches.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Deck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Deck Title *") }, singleLine = true)
                OutlinedTextField(value = titleUr, onValueChange = { titleUr = it }, label = { Text("Urdu Title (optional)") }, singleLine = true)
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Description") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Color:", style = MaterialTheme.typography.labelLarge)
                    swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .clickable { selectedHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedHex == hex) {
                                Icon(YaadIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, titleUr, subtitle, selectedHex) },
                enabled = title.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddCardDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String) -> Unit
) {
    var front by remember { mutableStateOf("") }
    var frontUr by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var backUr by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var phonetic by remember { mutableStateOf("") }
    var cloze by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Flashcard") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Front Prompt *") }, singleLine = true)
                OutlinedTextField(value = frontUr, onValueChange = { frontUr = it }, label = { Text("Front Urdu (optional)") }, singleLine = true)
                OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Back Meaning *") })
                OutlinedTextField(value = backUr, onValueChange = { backUr = it }, label = { Text("Back Urdu (optional)") })
                OutlinedTextField(value = example, onValueChange = { example = it }, label = { Text("Example Sentence") })
                OutlinedTextField(value = phonetic, onValueChange = { phonetic = it }, label = { Text("Pronunciation / Phonetic") }, singleLine = true)
                OutlinedTextField(value = cloze, onValueChange = { cloze = it }, label = { Text("Cloze ({{c1::term}})") })
                OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (comma separated)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(front, frontUr, back, backUr, example, phonetic, cloze, tags) },
                enabled = front.isNotBlank() && back.isNotBlank()
            ) { Text("Save Card") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
