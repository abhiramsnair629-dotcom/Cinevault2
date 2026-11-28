package com.cinevault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

private val Ink = Color(0xFF101116)
private val Panel = Color(0xFF1B1D25)
private val Gold = Color(0xFFD8B56D)
private val Muted = Color(0xFF9A9BA5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(applicationContext, LibraryDatabase::class.java, "cinevault.db").build()
        setContent { CineVaultApp(db.movieDao()) }
    }
}

@Composable
fun CineVaultApp(dao: MovieDao) {
    val scope = rememberCoroutineScope()
    val library by dao.observeAll().collectAsStateWithLifecycle(emptyList())
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SearchMovie>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("Home") }
    var selected by remember { mutableStateOf<SearchMovie?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Gold,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tab == "Search" || selected != null) {
                        IconButton(onClick = { selected = null; tab = "Home"; results = emptyList() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back home", tint = Gold)
                        }
                    } else {
                        Icon(Icons.Default.Home, contentDescription = null, tint = Gold)
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("CINEVAULT", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("YOUR PERSONAL SCREEN LIBRARY", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
                    }
                    Text("${library.size} SAVED", color = Muted, fontSize = 10.sp)
                }

                if (selected != null) {
                    DetailScreen(selected!!, onSave = { item ->
                        scope.launch { dao.save(Movie(item.id, item.title, item.mediaType, item.year, item.overview, item.posterPath)) }
                        selected = null; tab = "Home"; results = emptyList()
                    })
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Home", "Yet to Watch", "Watched").forEach { label ->
                            val active = tab == label
                            Surface(
                                color = if (active) Gold else Panel,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.weight(1f).clickable { tab = label }
                            ) {
                                Text(label, color = if (active) Ink else Color.White, fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 11.dp).wrapContentWidth(Alignment.CenterHorizontally))
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    if (tab == "Search") {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Icon(Icons.Default.Search, null, tint = Muted)
                            Spacer(Modifier.width(8.dp))
                            Box(Modifier.weight(1f)) {
                                if (query.isEmpty()) Text("Search movies or series...", color = Muted)
                                BasicTextField(query, { query = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White))
                            }
                            TextButton(onClick = {
                                if (query.isNotBlank()) {
                                    loading = true; error = null
                                    scope.launch {
                                        try { results = TmdbSearch.search(query) }
                                        catch (e: Exception) { error = e.message ?: "Search failed" }
                                        loading = false
                                    }
                                }
                            }) { Text("SEARCH", color = Gold) }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (loading) CircularProgressIndicator(color = Gold)
                        error?.let { Text(it, color = Color(0xFFFF8B8B), fontSize = 12.sp) }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(results) { item ->
                                SearchResultRow(item, onClick = { selected = item }, onAdd = {
                                    scope.launch { dao.save(Movie(item.id, item.title, item.mediaType, item.year, item.overview, item.posterPath)) }
                                })
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(if (tab == "Home") "YOUR LIBRARY" else tab.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { tab = "Search" }) { Icon(Icons.Default.Search, null, tint = Gold); Text(" Find titles", color = Gold) }
                        }
                        val shown = when (tab) {
                            "Watched" -> library.filter { it.watched }
                            "Yet to Watch" -> library.filter { !it.watched }
                            else -> library
                        }
                        if (shown.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.BookmarkAdd, null, tint = Gold, modifier = Modifier.size(42.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text("Your vault is waiting", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Search for a movie or series to add it.", color = Muted, fontSize = 12.sp)
                                    TextButton(onClick = { tab = "Search" }) { Text("SEARCH TITLES", color = Gold) }
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                                items(shown, key = { it.id }) { movie ->
                                    LibraryRow(movie,
                                        onToggle = { scope.launch { dao.setWatched(movie.id, !movie.watched) } },
                                        onDelete = { scope.launch { dao.delete(movie.id) } })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultRow(item: SearchMovie, onClick: () -> Unit, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).clickable { onClick() }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Poster(item.posterPath)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("${item.mediaType}  •  ${item.year}", color = Muted, fontSize = 11.sp)
        }
        TextButton(onClick = onAdd) { Text("＋ SAVE", color = Gold, fontSize = 11.sp) }
    }
}

@Composable
fun LibraryRow(movie: Movie, onToggle: () -> Unit, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Poster(movie.posterPath)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(movie.title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("${movie.mediaType}  •  ${movie.year}", color = Muted, fontSize = 11.sp)
            Text(if (movie.watched) "WATCHED" else "YET TO WATCH", color = Gold, fontSize = 9.sp, letterSpacing = 1.sp)
            Row {
                TextButton(onClick = onToggle, contentPadding = PaddingValues(end = 8.dp)) {
                    Text(if (movie.watched) "Undo" else "Mark watched", color = Gold, fontSize = 10.sp)
                }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(start = 4.dp)) {
                    Text("Remove", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun Poster(path: String?) {
    AsyncImage(
        model = path?.let { "https://image.tmdb.org/t/p/w185$it" },
        contentDescription = "Poster",
        modifier = Modifier.size(width = 62.dp, height = 92.dp).clip(RoundedCornerShape(8.dp)),
    )
}

@Composable
fun DetailScreen(item: SearchMovie, onSave: (SearchMovie) -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 12.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Poster(item.posterPath)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(item.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${item.mediaType}  •  ${item.year}", color = Gold, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("OVERVIEW", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        Text(item.overview.ifBlank { "No description available." }, color = Color.LightGray, lineHeight = 22.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onSave(item) }, colors = ButtonDefaults.buttonColors(containerColor = Gold), modifier = Modifier.fillMaxWidth()) {
            Text("ADD TO CINEVAULT", color = Ink, fontWeight = FontWeight.Bold)
        }
    }
}
