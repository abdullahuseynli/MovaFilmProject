package com.example.mova_projectfinal.navigation

import kotlinx.serialization.Serializable

sealed interface TabRoute {

    @Serializable
    data object Home : TabRoute

    @Serializable
    data object Explore : TabRoute

    @Serializable
    data object MyList : TabRoute

    @Serializable
    data object Download : TabRoute

    @Serializable
    data object Profile : TabRoute
}