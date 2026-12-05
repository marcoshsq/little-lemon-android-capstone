package com.littlelemon.menu.data

import kotlinx.serialization.Serializable

// Verified against Meta's menu-items-by-category.json:
// price is a JSON string, and category is an object containing title.
@Serializable
data class MenuResponse(val menu: List<NetworkMenuItem>)

@Serializable
data class NetworkMenuItem(
    val id: Int,
    val title: String,
    val price: String,
    val category: NetworkCategory
)

@Serializable
data class NetworkCategory(val title: String)
