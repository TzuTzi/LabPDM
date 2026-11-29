package com.example.labpdm.todo.ui.items

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labpdm.todo.data.Todo

typealias OnItemFn = (id: String?) -> Unit

@Composable
fun ItemList(itemList: List<Todo>, onItemClick: OnItemFn, modifier: Modifier) {
    Log.d("ItemList", "recompose")
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        items(itemList) { item ->
            ItemDetail(item, onItemClick)
        }
    }
}

@Composable
fun ItemDetail(item: Todo, onItemClick: OnItemFn) {
    Log.d("ItemDetail", "recompose id = ${item.id}")
    // Text follows the theme colour, so it is readable in dark mode too
    Text(
        text = item.task,
        fontSize = 24.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick(item.id) }
    )
}
