package com.elitesoft.consumer.data.model

import com.google.gson.annotations.SerializedName

// --- FETCH COMPLAINTS ---
data class ComplaintListRequest(
    @SerializedName("from_date") val fromDate: String,
    @SerializedName("to_date") val toDate: String,
    @SerializedName("customer_id") val customerId: String
)

data class ComplaintListResponse(
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String,
    @SerializedName("data") val result: List<RemoteComplaintItem>)

data class RemoteComplaintItem(
    @SerializedName("id") val id: Int,
    @SerializedName("complaint_number") val complaintNumber: String,
    @SerializedName("complaint_type") val complaintType: String,
    @SerializedName("note") val note: String?,
    @SerializedName("about_feedback") val aboutFeedback: String?,
    @SerializedName("status") val status: String,
    @SerializedName("date_time") val dateTime: String,
    @SerializedName("resolution") val resolution: String?,
    @SerializedName("responsible_person") val responsiblePerson: String?,
    @SerializedName("priority") val priority: String?,
    @SerializedName("material_name") val materialName: String?
)


data class ComplaintSaveRequest(
    @SerializedName("complaint_type") val complaintType: String,
    @SerializedName("note") val note: String,
    @SerializedName("route_id") val routeId: String,
    @SerializedName("material_id") val materialId: String,
    @SerializedName("brand_id") val brandId: String,
    @SerializedName("customer_id") val customerId: String,
    @SerializedName("warehouse_id") val warehouseId: String,
    @SerializedName("date_time") val dateTime: String,
    @SerializedName("about_feedback") val aboutFeedback: String,
    @SerializedName("images") val images: String,
    @SerializedName("status") val status: String
)

data class ComplaintSaveResponse(
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String,
    @SerializedName("data") val data: RemoteComplaintItem?
)
data class ComplaintTypeResponse(
    @SerializedName("Result") val result: List<RemoteComplaintType>,
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String
)

data class RemoteComplaintType(
    @SerializedName("complaint_type_id") val complaintTypeId: Int,
    @SerializedName("complaint_type_code") val complaintTypeCode: String,
    @SerializedName("complaint_type_name") val complaintTypeName: String
)
