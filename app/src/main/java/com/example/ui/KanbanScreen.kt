package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import com.example.data.TaskStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KanbanScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    
    val columns = listOf(
        "To Do" to TaskStatus.NOT_STARTED,
        "In Progress" to TaskStatus.IN_PROGRESS,
        "Completed" to TaskStatus.COMPLETED
    )
    
    val pagerState = rememberPagerState(pageCount = { columns.size })
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFDF8FD))) {
        Text(
            text = "Kanban Board",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
        
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            edgePadding = 16.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            columns.forEachIndexed { index, (title, status) ->
                val taskCount = tasks.count { it.status == status }
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = { 
                        Row {
                            Text(title, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = taskCount.toString(),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (pagerState.currentPage == index) Color(0xFF6750A4) else Color(0xFFEADDFF))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                color = if (pagerState.currentPage == index) Color.White else Color(0xFF21005D),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                )
            }
        }
        
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 16.dp
        ) { page ->
            val status = columns[page].second
            val columnTasks = tasks.filter { it.status == status }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color(0xFFF3EDF7))
                    .padding(8.dp)
            ) {
                if (columnTasks.isEmpty()) {
                    Text(
                        text = "No tasks in this stage.",
                        color = Color(0xFF49454F),
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(columnTasks, key = { it.id }) { task ->
                            TaskCard(task = task, modifier = Modifier.fillMaxWidth().padding(0.dp))
                        }
                    }
                }
            }
        }
    }
}
