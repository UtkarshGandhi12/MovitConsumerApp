package com.elitesoft.consumer.data.network

import com.elitesoft.consumer.data.model.BrandResponse
import com.elitesoft.consumer.data.model.DashboardRequest
import com.elitesoft.consumer.data.model.DashboardResponse
import com.elitesoft.consumer.data.model.MaterialResponse
import com.elitesoft.consumer.data.model.RouteOrderRequest
import com.elitesoft.consumer.data.model.RouteOrderResponse
import com.elitesoft.consumer.data.model.SendOtpRequest
import com.elitesoft.consumer.data.model.SendOtpResponse
import com.elitesoft.consumer.data.model.VerifyOtpRequest
import com.elitesoft.consumer.data.model.VerifyOtpResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("materialbrand_details")
    suspend fun getBrandDetails(): Response<BrandResponse>

    @GET("material_details/{routeid}")
    suspend fun getMaterialDetails(
        @Path("routeid") routeId: String
    ): Response<MaterialResponse>
    @POST("customer-send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

    @POST("customer-verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

    @POST("get_customer_route_order")
    suspend fun getCustomerRouteOrders(
        @Body request: RouteOrderRequest
    ): Response<RouteOrderResponse>

    @POST("customer-order-dashboard")
    suspend fun getCustomerDashboard(
        @Body request: DashboardRequest
    ): Response<DashboardResponse>
}
