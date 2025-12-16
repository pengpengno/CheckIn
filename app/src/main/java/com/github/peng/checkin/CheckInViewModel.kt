package com.github.peng.checkin

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

class CheckInViewModel : ViewModel() {

    private val _result = MutableStateFlow<CheckInState>(CheckInState.Idle)
    val result: StateFlow<CheckInState> = _result

    var username: String = ""
//    private set

//    fun setUsername(name: String) {
//        username = name
//    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun checkIn(type: Int, token: String) {
        viewModelScope.launch {
            val nowUtc = Clock.System.now()
            val now  = LocalDateTime.now()

            val timeInBeijing = nowUtc.toLocalDateTime(TimeZone.UTC)
//            val timeInBeijing = nowUtc.toLocalDateTime(TimeZone.of("Asia/Shanghai"))

            val dateStr = timeInBeijing.date.toString()
            val timeStr = timeInBeijing.time.toString()

            val scheduledTime = when (type) {
                1 -> "09:00:00" // 上班
                2 -> "18:00:00" // 下班
                else -> "00:00:00"
            }

            val body = CheckInBaseInfo(
                classesId_HR = "652445413218975744",
                attendanceTeamId_HR = "652445945937526784",
                departmentIds_HR = listOf("492224152862720006"),
                nameId_HR = "492225643128291352",
                date_HR = dateStr,
                time_HR = scheduledTime,
                checkInTime_HR = "$dateStr $timeStr",
                address_HR = "(121.44856,31.02477)",
//                address_HR = "(121.44856,31.02477)",
                addressBackstage_HR = "上海办公室（）",
                checkInResults_HR = 1,
                type_HR = type,
                periodNum_HR = 1,
                overtimeRulesId_HR = "652489754310344704",
                quantity_HR = 1,
                remarks_HR = ""
            )

            // 模拟网络请求
//            kotlinx.coroutines.delay(800)
            var de = checkInApi(token,body)
            _result.value = CheckInState.Success
        }
    }
}

sealed class CheckInState {
    object Idle : CheckInState()
    object Loading : CheckInState()
    object Success : CheckInState()
    data class Error(val message: String) : CheckInState()
}


@Serializable
data class CheckInObjectWrapper(
    val codename: String = "RawData_HR",
    val pageTypeId: String = "1",
    val pagecode: String = "0",
    val `object`: CheckInBaseInfo
)

@Serializable
data class CheckInBaseInfo(
    val classesId_HR: String = "652445413218975744",
    val attendanceTeamId_HR: String = "652445945937526784",
    val departmentIds_HR: List<String> = listOf("492224152862720006"),
    val nameId_HR: String = "492225643128291352",
    val date_HR: String,
    val time_HR: String,
    val checkInTime_HR: String,
    val address_HR: String = "(121.44856,31.02477)",
    val addressBackstage_HR: String = "上海办公室",
    val checkInResults_HR: Int = 1,
    val type_HR: Int,
    val periodNum_HR: Int = 1,
    val overtimeRulesId_HR: String = "652489754310344704",
    val quantity_HR: Int = 1,
    val remarks_HR: String = ""
)
