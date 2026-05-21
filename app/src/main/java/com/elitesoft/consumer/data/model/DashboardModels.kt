package com.elitesoft.consumer.data.model

import com.google.gson.annotations.SerializedName

data class DashboardRequest(
    @SerializedName("customer_id") val customerId: Int,
    @SerializedName("year") val year: Int
)

data class DashboardResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("customer_details") val customerDetails: CustomerDetails?,
    @SerializedName("summary") val summary: DashboardSummary?,
    @SerializedName("monthly_report") val monthlyReport: List<MonthlyReportItem> = emptyList()
)

data class CustomerDetails(
    @SerializedName("customer_id") val customerId: Int,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("address") val address: String
)

data class DashboardSummary(
    @SerializedName("year") val year: Int,
    @SerializedName("total_orders") val totalOrders: Int,
    @SerializedName("total_invoice_value") val totalInvoiceValue: String,
    @SerializedName("total_net_amount") val totalNetAmount: String,
    @SerializedName("total_outstanding_amount") val totalOutstandingAmount: Double
)

data class MonthlyReportItem(
    @SerializedName("month_number") val monthNumber: Int,
    @SerializedName("month_name") val monthName: String,
    @SerializedName("total_orders") val totalOrders: Int,
    @SerializedName("total_invoice_value") val totalInvoiceValue: String,
    @SerializedName("total_net_amount") val totalNetAmount: String
)