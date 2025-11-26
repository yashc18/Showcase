package com.example.showcase.data.repository

import com.example.showcase.data.model.Item
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun getItems(): Flow<List<Item>>
    fun getItemById(id: String): Flow<Item?>
}