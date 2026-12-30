package com.wajman.bazaosob.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wajman.bazaosob.PeopleViewModel

const val HOME_ROUTE = "home"

/** Trzy ekrany dostępne i z przycisków, i z dolnego paska. */
enum class Destination(val route: String, val label: String, val tab: String, val icon: ImageVector) {
    ADD("add", "Dodaj osobę", "Dodaj", Icons.Filled.Add),
    LIST("list", "Wyświetl listę danych", "Lista", Icons.AutoMirrored.Filled.List),
    DELETE("delete", "Usuń osobę", "Usuń", Icons.Filled.Delete),
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun PeopleApp(viewModel: PeopleViewModel = viewModel()) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val current = Destination.entries.find { it.route == entry?.destination?.route }
    val people by viewModel.people.collectAsState()
    val saving by viewModel.saving.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    // Ekran dodawania podstawia tu własną obsługę, żeby zapytać o porzucenie wpisanych danych.
    val backHandler = remember { BackHandlerHolder() }
    val goBack: () -> Unit = {
        focusManager.clearFocus()
        backHandler.onBack?.invoke() ?: navController.goHome()
    }

    Scaffold(
        modifier = Modifier.exposeTestTags(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(current?.label ?: "Baza osób") },
                navigationIcon = {
                    if (current != null) {
                        IconButton(onClick = goBack, modifier = Modifier.testTag("back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == current,
                        onClick = {
                            focusManager.clearFocus()
                            navController.open(destination)
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.tab) },
                        modifier = Modifier.testTag("tab_${destination.route}"),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HOME_ROUTE,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            composable(HOME_ROUTE) {
                HomeScreen(count = people?.size, onOpen = { navController.open(it) })
            }
            composable(Destination.ADD.route) {
                AddPersonScreen(
                    saving = saving,
                    saved = viewModel.saved,
                    backHandler = backHandler,
                    onSave = viewModel::add,
                    onLeave = { navController.goHome() },
                    onSaved = {
                        navController.navigate(Destination.LIST.route) {
                            popUpTo(HOME_ROUTE)
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Destination.LIST.route) {
                PeopleListScreen(people = people, onAdd = { navController.open(Destination.ADD) })
            }
            composable(Destination.DELETE.route) {
                DeletePersonScreen(people = people, onDelete = viewModel::delete)
            }
        }
    }
}

class BackHandlerHolder {
    var onBack: (() -> Unit)? = null
}

/** Pod każdym ekranem leży tylko ekran główny, więc „wstecz” zawsze prowadzi do niego. */
private fun NavHostController.open(destination: Destination) {
    navigate(destination.route) {
        popUpTo(HOME_ROUTE) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.goHome() {
    popBackStack(HOME_ROUTE, inclusive = false)
}
