package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class DeleteResponse(
    val success: Boolean,
    val message: String
)