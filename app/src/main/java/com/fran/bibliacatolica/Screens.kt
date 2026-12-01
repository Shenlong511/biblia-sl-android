@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.fran.bibliacatolica

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List as ListIcon
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val DEUTEROCANONICAL = setOf("TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA")

/** id, nombre, descripción, nombre corto */
private val TRANSLATIONS = listOf(
    listOf("vbl", "Versión Biblia Libre", "Español moderno", "VBL"),
    listOf("rv1909", "Reina-Valera 1909", "Español clásico, con la ortografía original", "RV1909"),
    listOf("bes", "Biblia Sencilla Católica", "Español muy sencillo, con los 73 libros", "Sencilla")
)

private fun shortName(id: String) = TRANSLATIONS.firstOrNull { it[0] == id }?.get(3) ?: "VBL"

private fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "Compartir versículo"))
}

private fun verseShareText(context: Context, v: VerseRef) =
    "${v.label}\n${v.text}\n— Biblia SL ${appVersion(context)}"

// ───────────────────────── Estructura común ─────────────────────────

/** Pantalla principal con barra superior que se esconde al bajar y barra de abajo. */
@Composable
fun TopLevelScaffold(
    title: String,
    current: String,
    nav: NavHostController,
    onDonate: () -> Unit,
    showTopBar: Boolean = true,
    content: @Composable (PaddingValues) -> Unit
) {
    val scroll = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        // Sin barra superior NO se conecta el deslizamiento de la barra: en 1.8
        // se tragaba todo el gesto y la pantalla de Inicio no se movía.
        modifier = if (showTopBar) Modifier.nestedScroll(scroll.nestedScrollConnection) else Modifier,
        topBar = {
            if (showTopBar) TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    IconButton(onClick = onDonate) {
                        Icon(Icons.Default.Favorite, contentDescription = "Donación")
                    }
                },
                scrollBehavior = scroll
            )
        },
        bottomBar = { AppNavBar(nav, current) }
    ) { pad -> content(pad) }
}

@Composable
fun AppNavBar(nav: NavHostController, current: String) {
    NavigationBar {
        NavBarEntry(nav, current, "home", "Inicio") { Icon(Icons.Default.Home, contentDescription = null) }
        NavBarEntry(nav, current, "bible", "Biblia") { Icon(Icons.AutoMirrored.Filled.ListIcon, contentDescription = null) }
        NavBarEntry(nav, current, "search", "Buscar") { Icon(Icons.Default.Search, contentDescription = null) }
        NavBarEntry(nav, current, "favorites", "Guardados") { Icon(Icons.Default.Star, contentDescription = null) }
        NavBarEntry(nav, current, "settings", "Ajustes") { Icon(Icons.Default.Settings, contentDescription = null) }
    }
}

@Composable
private fun RowScope.NavBarEntry(
    nav: NavHostController,
    current: String,
    key: String,
    label: String,
    icon: @Composable () -> Unit
) {
    NavigationBarItem(
        selected = current == key,
        onClick = {
            if (current != key) nav.goTop(if (key == "bible") "bible?t=AT" else key)
        },
        icon = icon,
        label = { Text(label, maxLines = 1) }
    )
}

// ───────────────────────── Inicio ─────────────────────────

@Composable
fun HomeScreen(
    repo: BibleRepository,
    userData: UserData,
    nav: NavHostController,
    translation: String,
    onDonate: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val daily by produceState<VerseRef?>(null, translation) {
        value = withContext(Dispatchers.IO) { repo.dailyVerse(translation) }
    }
    val lastRead by userData.lastReadFlow.collectAsState(initial = null)

    // 1.8: Inicio sin barra de texto arriba; el banner queda libre.
    TopLevelScaffold("Biblia SL", "home", nav, onDonate, showTopBar = false) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // El título ahora es parte de la lista: se desliza con ella, sin trabarse.
            item {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.title_biblia_sl),
                        contentDescription = "Biblia SL",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    // Acceso a la donación sobre el banner (antes estaba en la barra).
                    IconButton(
                        onClick = onDonate,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = "Donación", tint = Color.White)
                    }
                }
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "VERSÍCULO DEL DÍA",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        val d = daily
                        if (d != null) {
                            Text("“${d.text.trim()}”", style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(10.dp))
                            Text(d.label, fontWeight = FontWeight.Bold)
                            Text(
                                BibleRepository.translationLabel(translation),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    nav.navigate("reader/${d.bookId}/${d.chapter}?verse=${d.verse}")
                                }) { Text("Leer el capítulo") }
                                TextButton(onClick = { shareText(context, verseShareText(context, d)) }) {
                                    Text("Compartir")
                                }
                            }
                        } else {
                            Text("Cargando…")
                        }
                    }
                }
            }
            val lr = lastRead
            if (lr != null) {
                item {
                    val parts = lr.split(":")
                    val info = repo.bookById(parts[0])
                    FilledTonalButton(
                        onClick = {
                            if (parts.size == 2) nav.navigate("reader/${parts[0]}/${parts[1].toIntOrNull() ?: 1}")
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Continuar leyendo · ${info?.name ?: parts[0]} ${parts.getOrNull(1) ?: ""}")
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ElevatedCard(
                        onClick = { nav.goTop("bible?t=AT") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Antiguo Testamento", fontWeight = FontWeight.Bold)
                            Text("46 libros", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    ElevatedCard(
                        onClick = { nav.goTop("bible?t=NT") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Nuevo Testamento", fontWeight = FontWeight.Bold)
                            Text("27 libros", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { Text("Traducción", style = MaterialTheme.typography.titleSmall) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TRANSLATIONS.forEach { t ->
                        val sel = translation == t[0]
                        FilterChip(
                            selected = sel,
                            onClick = { scope.launch { userData.setTranslation(t[0]) } },
                            label = { Text(t[1]) },
                            leadingIcon = if (sel) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            } else null
                        )
                    }
                }
            }
            item {
                Text(
                    "Sin internet: todo el texto está guardado en tu teléfono. Los 7 libros " +
                        "deuterocanónicos se muestran con la Santa Biblia libre para el mundo.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ───────────────────────── Biblia (lista de libros) ─────────────────────────

@Composable
fun BibleScreen(repo: BibleRepository, nav: NavHostController, initialTestament: String, onDonate: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(if (initialTestament == "NT") 1 else 0) }
    val testament = if (tab == 0) "AT" else "NT"
    val books = remember(testament) { repo.books.filter { it.testament == testament } }
    TopLevelScaffold("Biblia", "bible", nav, onDonate) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Antiguo (46)") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Nuevo (27)") })
            }
            LazyColumn(Modifier.fillMaxSize()) {
                items(books, key = { it.id }) { book ->
                    ListItem(
                        headlineContent = { Text(book.name, fontWeight = FontWeight.SemiBold) },
                        supportingContent = when {
                            book.id in DEUTEROCANONICAL ->
                                ({ Text("Deuterocanónico · Santa Biblia libre para el mundo") })
                            book.id == "DAN" ->
                                ({ Text("Caps. 13–14 (Susana y Bel): Santa Biblia libre") })
                            else -> null
                        },
                        trailingContent = { Text("${book.chapters} cap.") },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { nav.navigate("chapters/${book.id}") }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

// ───────────────────────── Capítulos de un libro ─────────────────────────

@Composable
fun ChapterListScreen(
    repo: BibleRepository,
    userData: UserData,
    bookId: String,
    nav: NavHostController,
    translation: String
) {
    val info = repo.bookById(bookId)
    val read by userData.readFlow.collectAsState(initial = emptySet())
    val scroll = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(info?.name ?: "Libro", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                scrollBehavior = scroll
            )
        }
    ) { pad ->
        if (info == null) {
            Text("Libro no encontrado.", Modifier.padding(pad).padding(16.dp))
            return@Scaffold
        }
        val sourceText = when {
            info.id in DEUTEROCANONICAL -> info.sourceLabel
            info.id == "DAN" && translation == "rv1909" ->
                "Caps. 1–12: Reina-Valera 1909 · Caps. 13–14: Santa Biblia libre"
            info.id == "DAN" && translation == "bes" ->
                "Caps. 1–12: Biblia Sencilla Católica · Caps. 13–14: Santa Biblia libre"
            info.id == "DAN" -> info.sourceLabel
            translation == "rv1909" -> "Reina-Valera 1909 (dominio público)"
            translation == "bes" -> "Biblia Sencilla Católica (dominio público)"
            else -> info.sourceLabel
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(64.dp),
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Text(sourceText, style = MaterialTheme.typography.bodySmall)
            }
            items((1..info.chapters).toList()) { ch ->
                val isRead = "$bookId:$ch" in read
                Card(onClick = { nav.navigate("reader/$bookId/$ch") }) {
                    Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (isRead) "✓ $ch" else "$ch",
                            fontWeight = FontWeight.Bold,
                            color = if (isRead) MaterialTheme.colorScheme.primary else Color.Unspecified
                        )
                    }
                }
            }
        }
    }
}

// ───────────────────────── Lector ─────────────────────────

@Composable
fun ReaderScreen(
    repo: BibleRepository,
    userData: UserData,
    nav: NavHostController,
    bookId: String,
    startChapter: Int,
    startVerse: Int,
    fontScale: Float,
    translation: String
) {
    var book by remember { mutableStateOf<Book?>(null) }
    var failed by remember { mutableStateOf(false) }
    // El libro se carga fuera del hilo principal. Al cambiar de traducción se
    // sigue viendo el texto anterior hasta que llega el nuevo (sin parpadeo).
    LaunchedEffect(bookId, translation) {
        val b = withContext(Dispatchers.IO) { repo.loadBook(bookId, translation) }
        if (b != null) {
            book = b
            failed = false
        } else if (book == null) {
            failed = true
        }
    }
    var currentChapter by rememberSaveable { mutableStateOf(startChapter) }
    val b = book
    if (b == null || b.chapters.isEmpty()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(repo.bookById(bookId)?.name ?: "") },
                    navigationIcon = {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                        }
                    }
                )
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                if (failed || (b != null && b.chapters.isEmpty())) Text("No se pudo cargar este libro.")
                else CircularProgressIndicator()
            }
        }
        return
    }
    ReaderContent(
        userData = userData,
        nav = nav,
        book = b,
        bookId = bookId,
        initialChapter = currentChapter,
        onChapterChange = { currentChapter = it },
        startVerse = startVerse,
        fontScale = fontScale,
        translation = translation
    )
}

@Composable
private fun ReaderContent(
    userData: UserData,
    nav: NavHostController,
    book: Book,
    bookId: String,
    initialChapter: Int,
    onChapterChange: (Int) -> Unit,
    startVerse: Int,
    fontScale: Float,
    translation: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val favorites by userData.favoritesFlow.collectAsState(initial = emptySet())
    val notes by userData.notesFlow.collectAsState(initial = emptyMap())
    val read by userData.readFlow.collectAsState(initial = emptySet())
    val pageCount = book.chapters.size
    val firstChapter = remember { initialChapter }
    val pagerState = rememberPagerState(
        initialPage = (initialChapter - 1).coerceIn(0, pageCount - 1)
    ) { pageCount }
    val chapter = pagerState.currentPage + 1
    LaunchedEffect(chapter) {
        onChapterChange(chapter)
        userData.setLastRead("$bookId:$chapter")
    }
    var selected by remember { mutableStateOf<VerseRef?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    var showTranslationMenu by remember { mutableStateOf(false) }
    val isRead = "$bookId:$chapter" in read

    val topScroll = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val bottomScroll = BottomAppBarDefaults.exitAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier
            .nestedScroll(topScroll.nestedScrollConnection)
            .nestedScroll(bottomScroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { showPicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${book.info.name} $chapter", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Elegir capítulo")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    Box {
                        TextButton(onClick = { showTranslationMenu = true }) { Text(shortName(translation)) }
                        DropdownMenu(
                            expanded = showTranslationMenu,
                            onDismissRequest = { showTranslationMenu = false }
                        ) {
                            TRANSLATIONS.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t[1]) },
                                    onClick = {
                                        showTranslationMenu = false
                                        selected = null
                                        scope.launch { userData.setTranslation(t[0]) }
                                    },
                                    leadingIcon = if (translation == t[0]) {
                                        { Icon(Icons.Default.Check, contentDescription = null) }
                                    } else null
                                )
                            }
                        }
                    }
                    IconButton(onClick = { scope.launch { userData.toggleRead("$bookId:$chapter") } }) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = if (isRead) "Capítulo leído" else "Marcar como leído",
                            tint = if (isRead) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                scrollBehavior = topScroll
            )
        },
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                        enabled = pagerState.currentPage > 0
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Capítulo anterior") }
                    Spacer(Modifier.weight(1f))
                    Text("Capítulo $chapter de $pageCount", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        enabled = pagerState.currentPage < pageCount - 1
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Capítulo siguiente") }
                },
                scrollBehavior = bottomScroll
            )
        }
    ) { pad ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(pad),
            key = { it }
        ) { page ->
            ChapterPage(
                book = book,
                chapterIndex = page,
                bookId = bookId,
                fontScale = fontScale,
                favorites = favorites,
                notes = notes,
                scrollToVerse = if (page + 1 == firstChapter) startVerse else 0,
                onVerseClick = { selected = it }
            )
        }
    }

    // Selector de capítulo
    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            containerColor = LocalOpaqueSurface.current,
            title = { Text(book.info.name) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(56.dp),
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items((1..pageCount).toList()) { ch ->
                        val sel = ch == chapter
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier.height(44.dp).clip(shape)
                                .background(
                                    if (sel) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    showPicker = false
                                    scope.launch { pagerState.scrollToPage(ch - 1) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$ch",
                                color = if (sel) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Cerrar") } }
        )
    }

    // Hoja del versículo: favorito, nota, copiar y compartir.
    val sel = selected
    if (sel != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var noteDraft by remember(sel.key) { mutableStateOf(notes[sel.key] ?: "") }
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = sheetState,
            containerColor = LocalOpaqueSurface.current
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(sel.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(sel.text, style = MaterialTheme.typography.bodyLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isFav = sel.key in favorites
                    FilledTonalButton(onClick = { scope.launch { userData.toggleFavorite(sel.key) } }) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (isFav) "Quitar favorito" else "Favorito")
                    }
                    OutlinedButton(onClick = { shareText(context, verseShareText(context, sel)) }) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Compartir")
                    }
                    OutlinedButton(onClick = {
                        clipboard.setText(AnnotatedString("${sel.label}\n${sel.text}"))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                }
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Mi nota (se guarda en el teléfono)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        scope.launch { userData.saveNote(sel.key, noteDraft) }
                        selected = null
                    }) { Text("Guardar nota") }
                    if (sel.key in notes) {
                        TextButton(onClick = {
                            scope.launch { userData.saveNote(sel.key, "") }
                            selected = null
                        }) { Text("Borrar nota") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterPage(
    book: Book,
    chapterIndex: Int,
    bookId: String,
    fontScale: Float,
    favorites: Set<String>,
    notes: Map<String, String>,
    scrollToVerse: Int,
    onVerseClick: (VerseRef) -> Unit
) {
    val verses = book.chapters.getOrNull(chapterIndex) ?: emptyList()
    val chapter = chapterIndex + 1
    val source = book.chapterSources.getOrNull(chapterIndex) ?: book.info.source
    // Se saltan los versículos vacíos de la fuente sin cambiar la numeración.
    val visible = remember(verses) { verses.indices.filter { verses[it].isNotBlank() } }
    val listState = rememberLazyListState()
    LaunchedEffect(scrollToVerse) {
        if (scrollToVerse > 0) {
            val idx = visible.indexOf(scrollToVerse - 1)
            if (idx >= 0) listState.scrollToItem(idx + 1)
        }
    }
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val favBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val targetBg = MaterialTheme.colorScheme.tertiaryContainer
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item {
            Text(
                when (source) {
                    "spablm" -> "Santa Biblia libre para el mundo (dominio público)"
                    "rv1909" -> "Reina-Valera 1909 (dominio público)"
                    "bes" -> "Biblia Sencilla Católica (dominio público)"
                    else -> "Versión Biblia Libre"
                },
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
            )
        }
        items(visible.size) { idx ->
            val i = visible[idx]
            val ref = VerseRef(bookId, book.info.name, chapter, i + 1, verses[i])
            val isFav = ref.key in favorites
            val hasNote = notes.containsKey(ref.key)
            val bg = when {
                scrollToVerse == i + 1 -> targetBg
                isFav -> favBg
                else -> Color.Transparent
            }
            val styled = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = (12 * fontScale).sp,
                        baselineShift = BaselineShift.Superscript
                    )
                ) { append("${i + 1} ") }
                append(verses[i])
                if (isFav) withStyle(SpanStyle(color = primary)) { append(" ★") }
                if (hasNote) withStyle(SpanStyle(color = tertiary)) { append(" ✎") }
            }
            Text(
                styled,
                fontSize = (17 * fontScale).sp,
                lineHeight = (28 * fontScale).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable { onVerseClick(ref) }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

// ───────────────────────── Buscar ─────────────────────────

private fun highlight(text: String, query: String, color: Color): AnnotatedString {
    val needle = BibleRepository.fold(query.trim())
    if (needle.isEmpty()) return AnnotatedString(text)
    val folded = BibleRepository.fold(text)
    return buildAnnotatedString {
        var i = 0
        while (true) {
            val j = folded.indexOf(needle, i)
            if (j < 0) {
                append(text.substring(i))
                break
            }
            append(text.substring(i, j))
            withStyle(SpanStyle(background = color, fontWeight = FontWeight.Bold)) {
                append(text.substring(j, j + needle.length))
            }
            i = j + needle.length
        }
    }
}

@Composable
fun SearchScreen(
    repo: BibleRepository,
    nav: NavHostController,
    translation: String,
    state: SearchState,
    onDonate: () -> Unit
) {
    val scope = rememberCoroutineScope()
    fun runSearch() {
        val q = state.query
        state.searching = true
        scope.launch {
            val res = withContext(Dispatchers.Default) { repo.search(q, translation) }
            state.results = res
            state.searched = true
            state.searching = false
        }
    }
    // Si cambia la traducción, se repite la búsqueda para no mostrar texto viejo.
    LaunchedEffect(translation) { if (state.searched && state.query.isNotBlank()) runSearch() }
    val hl = MaterialTheme.colorScheme.primaryContainer

    TopLevelScaffold("Buscar", "search", nav, onDonate) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = { state.query = it },
                label = { Text("Cita o palabra (Juan 3:16, amor…)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = {
                            state.query = ""
                            state.results = emptyList()
                            state.searched = false
                        }) { Icon(Icons.Default.Clear, contentDescription = "Borrar") }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Sin internet, en ${BibleRepository.translationLabel(translation)}. No importan los acentos.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 6.dp)
            )
            when {
                state.searching -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.searched && state.results.isEmpty() -> Text("Sin resultados.", Modifier.padding(8.dp))
                else -> {
                    if (state.results.size >= 100) {
                        Text("Mostrando los primeros 100 resultados.", style = MaterialTheme.typography.bodySmall)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.results) { ref ->
                            Card(
                                onClick = {
                                    nav.navigate("reader/${ref.bookId}/${ref.chapter}?verse=${ref.verse}")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(ref.label, fontWeight = FontWeight.Bold)
                                    Text(highlight(ref.text, state.query, hl))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── Guardados ─────────────────────────

@Composable
fun FavoritesScreen(
    repo: BibleRepository,
    userData: UserData,
    nav: NavHostController,
    translation: String,
    onDonate: () -> Unit
) {
    val favorites by userData.favoritesFlow.collectAsState(initial = emptySet())
    val notes by userData.notesFlow.collectAsState(initial = emptyMap())
    val scope = rememberCoroutineScope()
    val items by produceState<List<VerseRef>>(emptyList(), favorites, notes, translation) {
        value = withContext(Dispatchers.IO) {
            (favorites + notes.keys).mapNotNull { key ->
                val p = key.split(":")
                if (p.size != 3) null
                else {
                    val c = p[1].toIntOrNull()
                    val v = p[2].toIntOrNull()
                    if (c == null || v == null) null else repo.getVerse(p[0], c, v, translation)
                }
            }.sortedWith(compareBy({ repo.bookOrder(it.bookId) }, { it.chapter }, { it.verse }))
        }
    }
    TopLevelScaffold("Guardados", "favorites", nav, onDonate) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "Favoritos (${favorites.size}) · Notas (${notes.size}) · ${BibleRepository.translationLabel(translation)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (favorites.isEmpty() && notes.isEmpty()) {
                item {
                    Text(
                        "Aún no hay nada guardado. En el lector, toca un versículo para marcarlo " +
                            "como favorito o escribirle una nota.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(items, key = { it.key }) { ref ->
                Card(
                    onClick = { nav.navigate("reader/${ref.bookId}/${ref.chapter}?verse=${ref.verse}") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(ref.label, fontWeight = FontWeight.Bold)
                        if (ref.text.isNotBlank()) Text(ref.text)
                        notes[ref.key]?.let {
                            Spacer(Modifier.height(4.dp))
                            Text("✎ $it", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (ref.key in favorites) {
                                TextButton(onClick = { scope.launch { userData.toggleFavorite(ref.key) } }) {
                                    Text("Quitar favorito")
                                }
                            }
                            if (notes.containsKey(ref.key)) {
                                TextButton(onClick = { scope.launch { userData.saveNote(ref.key, "") } }) {
                                    Text("Borrar nota")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── Ajustes ─────────────────────────

// Colores para fondo, tarjetas y letras (los mismos 30 de la versión 1.6).
val NeonColorOptions: List<Pair<String, Color>> = listOf(
    "Azul neón" to Color(0xFF2196F3),
    "Celeste" to Color(0xFF4FC3F7),
    "Turquesa" to Color(0xFF00BCD4),
    "Verde neón" to Color(0xFF4CAF50),
    "Esmeralda" to Color(0xFF00C853),
    "Amarillo neón" to Color(0xFFCCFF00),
    "Amarillo" to Color(0xFFFFC107),
    "Dorado" to Color(0xFFFFD700),
    "Naranja neón" to Color(0xFFFF9800),
    "Rojo neón" to Color(0xFFF44336),
    "Rosa neón" to Color(0xFFFF2E9A),
    "Rosa" to Color(0xFFE91E63),
    "Fucsia" to Color(0xFFE040FB),
    "Morado neón" to Color(0xFF9C27B0),
    "Rojo" to Color(0xFFD32F2F),
    "Negro" to Color(0xFF000000),
    "Azul" to Color(0xFF1565C0),
    "Azul marino" to Color(0xFF0D47A1),
    "Índigo" to Color(0xFF3F51B5),
    "Violeta" to Color(0xFF7C4DFF),
    "Morado" to Color(0xFF6A1B9A),
    "Blanco" to Color(0xFFFFFFFF),
    "Gris" to Color(0xFF9E9E9E),
    "Gris oscuro" to Color(0xFF424242),
    "Café" to Color(0xFF795548),
    "Verde" to Color(0xFF2E7D32),
    "Lima" to Color(0xFFCDDC39),
    "Naranja" to Color(0xFFEF6C00),
    "Coral" to Color(0xFFFF7043),
    "Rosa claro" to Color(0xFFF8BBD0)
)

@Composable
fun ColorPickerRow(selectedName: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NeonColorOptions.forEach { (name, color) ->
            val selected = name == selectedName
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Gray,
                        shape = CircleShape
                    )
                    .background(color, CircleShape)
                    .clickable { onSelect(name) }
            )
        }
    }
}

@Composable
fun ColorSettingRow(title: String, selectedName: String, transparency: Float, onSave: (String, Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$title · $selectedName")
        ColorPickerRow(selectedName = selectedName, onSelect = { onSave(it, transparency) })
        Slider(value = transparency, onValueChange = { onSave(selectedName, it) }, valueRange = 0f..1f)
        Text("Transparencia: ${(transparency * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
        if (selectedName != "Original") {
            TextButton(onClick = { onSave("Original", 0f) }) { Text("Quitar color (volver al original)") }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun SettingsScreen(userData: UserData, nav: NavHostController, translation: String, onDonate: () -> Unit) {
    val context = LocalContext.current
    val fontScale by userData.fontFlow.collectAsState(initial = 1.0f)
    val themeMode by userData.themeModeFlow.collectAsState(initial = "system")
    val dynamic by userData.dynamicFlow.collectAsState(initial = false)
    val bgColorName by userData.bgColorFlow.collectAsState(initial = "Original")
    val bgTransparency by userData.bgTransparencyFlow.collectAsState(initial = 0f)
    val cardColorName by userData.cardColorFlow.collectAsState(initial = "Original")
    val cardTransparency by userData.cardTransparencyFlow.collectAsState(initial = 0f)
    val textColorName by userData.textColorFlow.collectAsState(initial = "Original")
    val textTransparency by userData.textTransparencyFlow.collectAsState(initial = 0f)
    val scope = rememberCoroutineScope()

    TopLevelScaffold("Ajustes", "settings", nav, onDonate) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionTitle("Traducción") }
            items(TRANSLATIONS) { t ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .selectable(
                            selected = translation == t[0],
                            onClick = { scope.launch { userData.setTranslation(t[0]) } },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = translation == t[0], onClick = null)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(t[1])
                        Text(t[2], style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item { SectionTitle("Apariencia") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system" to "Sistema", "light" to "Claro", "dark" to "Oscuro").forEach { (id, label) ->
                        FilterChip(
                            selected = themeMode == id,
                            onClick = { scope.launch { userData.setThemeMode(id) } },
                            label = { Text(label) }
                        )
                    }
                }
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Colores del sistema")
                            Text("Usa los colores de tu fondo de pantalla (Android 12+).", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = dynamic, onCheckedChange = { scope.launch { userData.setDynamic(it) } })
                    }
                }
            }
            item {
                Text("Tamaño de letra")
                Slider(
                    value = fontScale,
                    onValueChange = { scope.launch { userData.setFontScale(it) } },
                    valueRange = 0.8f..1.6f,
                    steps = 7
                )
                Text(
                    "En el principio, Dios creó los cielos y la tierra.",
                    fontSize = (17 * fontScale).sp,
                    lineHeight = (28 * fontScale).sp
                )
            }

            item { SectionTitle("Colores personalizados") }
            item {
                ColorSettingRow("Color de fondo", bgColorName, bgTransparency) { n, t ->
                    scope.launch { userData.saveBgColor(n, t) }
                }
            }
            item {
                ColorSettingRow("Color de tarjetas", cardColorName, cardTransparency) { n, t ->
                    scope.launch { userData.saveCardColor(n, t) }
                }
            }
            item {
                ColorSettingRow("Color de letras", textColorName, textTransparency) { n, t ->
                    scope.launch { userData.saveTextColor(n, t) }
                }
            }
            item {
                Text(
                    "Con el tema oscuro el color de fondo queda desactivado.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            item { SectionTitle("Fuentes del texto") }
            item {
                Text(
                    "• Versión Biblia Libre (CC BY-SA 4.0, © 2018–2020 Jonathan Gallagher y Shelly Barrios de Avila): 66 libros.\n" +
                        "• Reina-Valera 1909 (dominio público, eBible.org): 66 libros, ortografía original de 1909.\n" +
                        "• Biblia Sencilla Católica: 66 libros de la Biblia en Español Sencillo (eBible.org) más los " +
                        "deuterocanónicos de la Santa Biblia libre para el mundo.\n" +
                        "• Santa Biblia libre para el mundo (dominio público, eBible.org): Tobías, Judit, Sabiduría, " +
                        "Eclesiástico, Baruc, 1 y 2 Macabeos, y Daniel 13–14 (Susana y Bel).\n" +
                        "• Esta app no usa internet. Todo el texto está dentro de la app.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            item {
                Text(
                    "Biblia SL · versión ${appVersion(context)} · 73 libros",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ───────────────────────── Donación ─────────────────────────

/** Ventana de donación a pantalla completa, con botones para copiar cada cuenta. */
@Composable
fun DonationDialog(onClose: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Cerrar") }
            }
            Image(
                painter = painterResource(id = R.drawable.donacion),
                contentDescription = "Donación a la Cuenta Nu de Débito",
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.FillWidth
            )
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Número de cuenta (Nu de Débito)", fontWeight = FontWeight.Bold)
                    Text("5195 3773 1452 7450")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        clipboard.setText(AnnotatedString("5195377314527450"))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                }
            }
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("CLABE SPEI", fontWeight = FontWeight.Bold)
                    Text("638180010171917003")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        clipboard.setText(AnnotatedString("638180010171917003"))
                        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                }
            }
            Button(
                onClick = {
                    clipboard.setText(
                        AnnotatedString("Cuenta Nu: 5195377314527450\nCLABE SPEI: 638180010171917003")
                    )
                    Toast.makeText(context, "Cuentas copiadas", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Copiar las dos cuentas") }
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Cerrar") }
        }
    }
}
