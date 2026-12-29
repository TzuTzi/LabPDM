package com.example.labpdm.todo.ui.items

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labpdm.todo.data.local.LOCAL_ID_PREFIX
import com.example.labpdm.todo.data.local.SyncState
import com.example.labpdm.todo.data.local.TodoEntity
import com.example.labpdm.todo.ui.formatDueDate

typealias OnItemFn = (id: String?) -> Unit

@Composable
fun ItemList(itemList: List<TodoEntity>, onItemClick: OnItemFn, modifier: Modifier) {
    Log.d("ItemList", "recompose")
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // with a key, rows that are added, removed or moved slide to their place
        items(itemList, key = { it.id }) { item ->
            Column(modifier = Modifier.animateItem()) {
                ItemDetail(item, onItemClick)
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun ItemDetail(item: TodoEntity, onItemClick: OnItemFn) {
    Log.d("ItemDetail", "recompose id = ${item.id}")
    // the row fades to a new colour when its state changes, e.g. when it is sent to the server
    val background by animateColorAsState(
        targetValue = when (item.syncState) {
            SyncState.PENDING_CREATE, SyncState.PENDING_UPDATE ->
                MaterialTheme.colorScheme.secondaryContainer
            SyncState.FAILED -> MaterialTheme.colorScheme.errorContainer
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 500),
        label = "rowBackground"
    )
    // a finished to-do is dimmed
    val textAlpha by animateFloatAsState(
        targetValue = if (item.done) 0.5f else 1f,
        label = "doneAlpha"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .clickable { onItemClick(item.id) }
            .padding(vertical = 8.dp)
            .animateContentSize()
    ) {
        // Text follows the theme colour, so it is readable in dark mode too
        Text(
            text = item.task,
            fontSize = 24.sp,
            modifier = Modifier.alpha(textAlpha),
            textDecoration = if (item.done) TextDecoration.LineThrough else null
        )
        when (item.syncState) {
            SyncState.PENDING_CREATE, SyncState.PENDING_UPDATE -> Text("Waiting to be sent to the server")
            SyncState.FAILED -> Text("The server refused this to-do")
        }
        Text(text = "ID: ${if (item.id.startsWith(LOCAL_ID_PREFIX)) "-" else item.id}")
        Text(text = "Due date: ${formatDueDate(item.dueDate)}")
        Text(text = "Done: ${if (item.done) "Yes" else "No"}")
        Text(text = "Version: ${item.version}")
        Text(text = "Client ID: ${item.clientId ?: "-"}")
    }
}
