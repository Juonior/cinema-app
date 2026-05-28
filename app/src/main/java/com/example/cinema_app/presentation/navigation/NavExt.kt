package com.example.cinema_app.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * Switches to a top-level (bottom-bar) destination, clearing anything stacked on top
 * of the start destination.
 *
 * Used by the bottom bar and by flows that land on a tab (e.g. the booking success
 * screen → "На главную"/"Мои билеты"). We deliberately avoid `saveState`/`restoreState`
 * here: in this single-graph setup, navigating to HOME (which is also the `popUpTo`
 * target) with `restoreState` could fail to actually leave the previous screen. Plain
 * `popUpTo(start)` + `launchSingleTop` is deterministic, and HOME is never removed from
 * the back stack so its scroll/state is preserved anyway.
 */
fun NavController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}
