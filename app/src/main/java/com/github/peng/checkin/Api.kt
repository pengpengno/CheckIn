package com.github.peng.checkin

import io.ktor.client.HttpClient
import io.ktor.client.call.body
//import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
@Serializable
data class LoginRequest(val username: String, val password: String, val companyCode: String)
@Serializable
data class LoginResponse(val token: String)

suspend fun loginApi(request: LoginRequest): LoginResponseWrapper {
    val response = httpClient.post("https://my.elsbiz.com/engine/organization/login/v1/loginByUsernamePassword") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }
    return response.body()
}
@Serializable
data class LoginResponseWrapper(
    val content: LoginContent
)

@Serializable
data class LoginContent(
    val token: String
    // 你也可以加上其他字段，比如：
    // val changePasswordStatus: Int,
    // val updateSignatureStatus: Int,
    // val contacts: List<Any>
)

suspend fun checkInApi(token: String, request: CheckInBaseInfo) :String{
    val req = CheckInObjectWrapper(
        codename = "RawData_HR",
        pagecode = "0",
        pageTypeId = "1",
        `object` = request)
    val jsonString = Json.encodeToString(CheckInObjectWrapper.serializer(), req)

    val response = httpClient.post("https://my.elsbiz.com/engine/form/generalForm/v1/addOrUpdateSingleObject") {
        header("Authorization", token)
        contentType(ContentType.Application.Json)

        setBody(req
        )
    }
    return response.body()
}

val httpClient = HttpClient() {
//val httpClient = HttpClient(CIO) {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true // ✅ 关键：序列化默认值字段

        })
    }
//    install(Logging) {
//        logger = Logger.DEFAULT
//        level = LogLevel.ALL  // 打印所有信息，包括 body
//    }
}
