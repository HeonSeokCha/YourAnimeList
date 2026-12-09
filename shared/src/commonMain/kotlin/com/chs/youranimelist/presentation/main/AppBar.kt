package com.chs.youranimelist.presentation.main

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.twotone.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import com.chs.youranimelist.presentation.ui.theme.Red500
import com.chs.youranimelist.res.Res
import com.chs.youranimelist.res.app_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppBar(
    backStack: SnapshotStateList<MainScreen>,
    onSearch: (String) -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateSetting: () -> Unit,
    onBack: () -> Unit
) {
    when (backStack.last()) {
        is MainScreen.SortList, is MainScreen.Setting -> {
            TopAppBar(
                title = {},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Red500,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }

        is MainScreen.Search -> {
            SearchAppBar(
                onSearch = onSearch,
                onBack = onBack,
            )
        }

        else -> {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.app_name),
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Red500,
                    actionIconContentColor = Color.White
                ),
                actions = {

                    Row {
                        IconButton(onClick = onNavigateSetting) {
                            Icon(Icons.Default.Settings, null)
                        }

                        IconButton(onClick = onNavigateSearch) {
                            Icon(
                                imageVector = Icons.TwoTone.Search,
                                contentDescription = null
                            )
                        }
                    }
                }
            )
        }
    }
}