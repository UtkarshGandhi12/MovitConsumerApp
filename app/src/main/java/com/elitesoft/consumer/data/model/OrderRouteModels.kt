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

// --- ORDER SAVE PAYLOADS ---
data class OrderSaveRequest(
    @SerializedName("trip_id") val tripId: Int,
    @SerializedName("warehouse_id") val warehouseId: Int,
    @SerializedName("order_date") val orderDate: String,
    @SerializedName("customer_id") val customerId: Int,
    @SerializedName("route_id") val routeId: Int,
    @SerializedName("trading_center_id") val tradingCenterId: Int,
    @SerializedName("remark") val remark: String,
    @SerializedName("currency_id") val currencyId: Int,
    @SerializedName("total_gross") val totalGross: Double,
    @SerializedName("total_vat") val totalVat: Double,
    @SerializedName("net_total_amount") val netTotalAmount: Double,
    @SerializedName("total_discount") val totalDiscount: Double,
    @SerializedName("total_invioce_value") val totalInvoiceValue: Double,
    @SerializedName("footer_total") val footerTotal: Double,
    @SerializedName("is_deliver") val isDeliver: Int,
    @SerializedName("route_delivery_date") val routeDeliveryDate: String,
    @SerializedName("latitude") val latitude: String,
    @SerializedName("longitude") val longitude: String,
    @SerializedName("Item") val items: List<OrderSaveItem>
)

data class OrderSaveItem(
    @SerializedName("material_id") val materialId: Int,
    @SerializedName("uom_id") val uomId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unite_price") val unitPrice: Double,
    @SerializedName("discount") val discount: Double,
    @SerializedName("discount_id") val discountId: Int
)

// --- ORDER SAVE RESPONSE ---
data class OrderSaveResponse(
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String,
    @SerializedName("order_number") val orderNumber: String?,
    @SerializedName("data") val data: OrderSaveResponseData?
)

data class OrderSaveResponseData(
    @SerializedName("order_header") val orderHeader: OrderHeaderDetails?,
    @SerializedName("order_items") val orderItems: List<OrderSavedItemRemote> = emptyList()
)

data class OrderHeaderDetails(
    @SerializedName("id") val id: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("status") val status: String,
    @SerializedName("total_invoice_value") val totalInvoiceValue: String
)

data class OrderSavedItemRemote(
    @SerializedName("id") val id: Int,
    @SerializedName("material_id") val materialId: Int,
    @SerializedName("total") val total: String
)