package com.example.showcase.data.repository

import com.example.showcase.data.model.Item
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeItemRepository @Inject constructor() : ItemRepository {

    private val itemsFlow = MutableStateFlow(
        listOf(
            Item(
                id = "1",
                title = "Aurora Lamp",
                shortDescription = "xyz",
                description = "asdasdadasdasdadasdas",
                imageUrl = "https://example.com/aurora-lamp.jpg"
            ),
            Item(
                id = "2", 
                title = "Wireless Headphones",
                shortDescription = "Premium wireless headphones",
                description = "High-quality wireless headphones ",
                imageUrl = "https://example.com/wireless-headphones.jpg"
            ),
            Item(
                id = "3",
                title = "Smart Watch",
                shortDescription = "Fitness tracking smartwatch",
                description = "Advanced fitness tracking smartwatch featuring heart rate monitoring.",
                imageUrl = "https://example.com/smart-watch.jpg"
            ),
            Item(
                id = "4",
                title = "Portable Speaker",
                shortDescription = "Compact Bluetooth speaker with rich sound",
                description = "Portable Bluetooth speaker delivering rich, good sound in a compact design.",
                imageUrl = "https://example.com/portable-speaker.jpg"
            ),
            Item(
                id = "5",
                title = "Coffee Maker",
                shortDescription = "drip coffee maker",
                description = " coffee maker with thermal carafe,brew functionality, and customizable strength settings. ",
                imageUrl = "https://example.com/coffee-maker.jpg"
            ),
            Item(
                id = "6",
                title = "Sneakers",
                shortDescription = "Nike Air Jordan",
                description = " coffee maker with thermal carafe,brew functionality, and customizable strength settings. ",
                imageUrl = "https://example.com/coffee-maker.jpg"
            )
        )
    )

    override fun getItems(): Flow<List<Item>> = itemsFlow

    override fun getItemById(id: String): Flow<Item?> =
        itemsFlow.map { list -> list.find { it.id == id } }
}



