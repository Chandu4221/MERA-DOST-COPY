package com.meradost.data.models.login


import com.google.gson.annotations.SerializedName

data class LoginResDto(

    @SerializedName("user_Id")
    val userId:String,

    @SerializedName("mobileNumber")
    val mobileNumber: String,

    @SerializedName("token")
    val token: String,
    
    @SerializedName("username")
    val username: String
)