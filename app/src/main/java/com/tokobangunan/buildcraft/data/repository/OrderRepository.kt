package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getAllOrders(): Flow<List<OrderEntity>>
    suspend fun getOrderById(orderId: String): OrderEntity?
    suspend fun createOrder(order: OrderEntity)
}
