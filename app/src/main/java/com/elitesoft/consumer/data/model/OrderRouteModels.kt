package com.elitesoft.consumer.data.model

import com.google.gson.annotations.SerializedName

// API Request Body Object
data class RouteOrderRequest(
    @SerializedName("from_date") val fromDate: String,
    @SerializedName("to_date") val toDate: String,
    @SerializedName("customer_id") val customerId: Int
)

// API Parent Response Wrapper
data class RouteOrderResponse(
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String,
    @SerializedName("data") val data: List<RouteOrderData>
)

data class RouteOrderData(
    @SerializedName("header") val header: OrderHeader,
    @SerializedName("details") val details: List<OrderDetailItem>
)

data class OrderHeader(
    @SerializedName("id") val id: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("order_date") val orderDate: String,
    @SerializedName("route_delivery_date") val deliveryDate: String,
    @SerializedName("customer_id") val customerId: Int,
    @SerializedName("status") val status: String,
    @SerializedName("total_invoice_value") val totalInvoiceValue: String,
    @SerializedName("net_total_amount") val netTotalAmount: String,
    @SerializedName("total_vat") val totalVat: String,
    @SerializedName("total_discount") val totalDiscount: String,
    @SerializedName("remark") val remark: String?
)

data class OrderDetailItem(
    @SerializedName("id") val id: Int,
    @SerializedName("material_id") val materialId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unite_price") val unitPrice: String,
    @SerializedName("total") val lineTotal: String,
    @SerializedName("material_name") val materialName: String
)