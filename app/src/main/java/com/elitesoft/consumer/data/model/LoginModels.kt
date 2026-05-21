package com.elitesoft.consumer.data.model

import com.google.gson.annotations.SerializedName

data class SendOtpRequest(
    @SerializedName("login") val login: String
)

data class SendOtpResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String
)

data class VerifyOtpRequest(
    @SerializedName("login") val login: String,
    @SerializedName("otp") val otp: String
)

data class VerifyOtpResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: CustomerData?
)

data class CustomerData(
    val id: Int?,
    val company_id: Int?,
    val customer_type: Int?,
    val warehouse_id: Int?,
    val efris_category: String?,
    val image: String?,
    val customer_category: String?,
    val customer_sub_category: String?,
    val efris_posted: String?,
    val customer_code: String?,
    val EDS_customer_from: String?,
    val customer_name: String?,
    val tin_no: String?,
    val address: String?,
    val ura_live_date: String?,
    val p_12: String?,
    val cron_job_p12: String?,
    val device_no: String?,
    val password_p12: String?,
    val city_id: Int?,
    val country_id: Int?,
    val email: String?,
    val otp: String?,
    val contact_no: String?,
    val payment_term: Int?,
    val credit_limit: String?,
    val credit_days: Int?,
    val region: String?,
    val route_id: Int?,
    val trading_center_id: Int?,
    val created_by_salesman: String?,
    val sub_region: String?,
    val bank_account_name1: String?,
    val bank_account_number1: String?,
    val bank_branch1: String?,
    val bank_account_name2: String?,
    val bank_account_number2: String?,
    val bank_branch2: String?,
    val latitude: String?,
    val longitude: String?,
    val thresold_frequency: String?,
    val erp_customer: String?,
    val credit_balance: String?,
    val extra_credit_percentage: String?,
    val created_user: Int?,
    val updated_user: Int?,
    val status: String?,
    val created_at: String?,
    val updated_at: String?,
    val salesman_id_for_mobile: Int?,
    val distributor_id_for_mobile: Int?,
    val day_of_visit: String?,
    val warehouse_for_mobile: String?,
    val language_for_mobile: String?,
    val gl_code: String?,
    val gl_id: Int?,
    val revenu_gl: Int?,
    val owner_name: String?,
    val distributor: String?,
    val approved_by: String?,
    val approved_date: String?,
    val cancel_by: String?,
    val cancel_date: String?,
    val currency_id: Int?,
    val full_credit: String?,
    val used_credit: String?,
    val discount_below_60k: String?,
    val structure_type: String?,
    val discount_category: String?,
    val discount_above_60k: String?,
    val outlet_manager_con_no: String?,
    val comments: String?,
    val customer_business_type: String?,
    val estimated_monthly_revenue: String?,
    val estimated_stock_holding_ugx: String?,
    val outlet_tag_no: String?,
    val outlet_business_name: String?,
    val lead_customer: Int?,
    val ib_customer_type: String?
)