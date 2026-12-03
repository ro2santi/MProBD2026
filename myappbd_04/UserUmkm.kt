package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class UserUmkm(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String = "",
    @SerializedName("role") val role: String // OWNER, ADMIN, MEMBER
)