package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.dao.OrderDao
import com.tokobangunan.buildcraft.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

class OrderRepositoryImpl(
    private val orderDao: OrderDao
) : OrderRepository {

    override fun getAllOrders(): Flow<List<OrderEntity>> = orderDao.getAllOrders()

    override suspend fun getOrderById(orderId: String): OrderEntity? = orderDao.getOrderById(orderId)

    override suspend fun createOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
    }
}
