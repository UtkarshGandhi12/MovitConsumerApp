package com.elitesoft.consumer.data.model

import com.google.gson.annotations.SerializedName

// --- Brand Details Models ---
data class BrandResponse(
    @SerializedName("Result") val result: List<BrandDetail>,
    @SerializedName("API_Status") val apiStatus: Int,
    @SerializedName("Message") val message: String
)

data class BrandDetail(
    @SerializedName("brand_code") val brandCode: String,
    @SerializedName("brand_id") val brandId: Int,
    @SerializedName("brand_name") val brandName: String
)

data class MaterialResponse(
    @SerializedName("Result") val result: List<MaterialDetail>
)

data class MaterialDetail(
    @SerializedName("material_id") val materialId: Int,
    @SerializedName("material_code") val materialCode: String,
    @SerializedName("material_name") val materialName: String,
    @SerializedName("brand_id") val brandId: String,
    @SerializedName("Material_uom") val materialUomList: List<MaterialUomDetail>
)

data class MaterialUomDetail(
    @SerializedName("uom_id") val uomId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("size") val size: Int,
    @SerializedName("price") val price: Double
)