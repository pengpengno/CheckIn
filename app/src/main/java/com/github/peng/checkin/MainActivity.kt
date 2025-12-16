package com.github.peng.checkin

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.peng.checkin.ui.theme.CheckInTheme
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

class MainActivity : ComponentActivity() {



    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {


         val loginViewModel = LoginViewModel(applicationContext)
         val checkInViewModel = CheckInViewModel()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CheckInTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        AppScreen(
                            loginViewModel = loginViewModel,
                            checkInViewModel = checkInViewModel
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppScreen(
    loginViewModel: LoginViewModel,
    checkInViewModel: CheckInViewModel
) {
    val loginState by loginViewModel.loginState.collectAsState()

    if (loginState is LoginState.Success) {
        // 登录成功后传递用户名给打卡 ViewModel
        checkInViewModel.username = loginViewModel.getSavedUsername()?: ""
        CheckInScreen(viewModel = checkInViewModel,loginViewModel = loginViewModel)
    } else {
        LoginScreen(viewModel = loginViewModel)
    }
}
//
//@Composable
//fun LoginScreen(viewModel: LoginViewModel) {
//    var username by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//    var companyCode by remember { mutableStateOf("elsbiz") }
//
//    var expanded by remember { mutableStateOf(false) }
//
//    val loginState by viewModel.loginState.collectAsState()
////    val savedUsers by viewModel.savedUsers.collectAsState(initial = emptyList())
//  // 自动登录逻辑
//    viewModel.autoLoginIfPossible()
//    Column(modifier = Modifier.padding(16.dp)) {
//        Text("登录", style = MaterialTheme.typography.titleLarge)
//        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("用户名") })
//        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("密码") })
//        OutlinedTextField(value = companyCode, onValueChange = { companyCode = it }, label = { Text("公司代码") })
//        Button(
//            onClick = { viewModel.login(username, password, companyCode) },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("登录")
//        }
//
//        when (loginState) {
//            is LoginState.Success -> Text("登录成功！", color = Color.Green)
//            is LoginState.Error -> Text("登录失败: ${(loginState as LoginState.Error).message}", color = Color.Red)
//            else -> {}
//        }
//    }
//}
//
//@RequiresApi(Build.VERSION_CODES.O)
//@Composable
//fun CheckInScreen(viewModel: CheckInViewModel,loginViewModel: LoginViewModel) {
//    val currentTime = remember { mutableStateOf(LocalDateTime.now()) }
//    val checkInResult by viewModel.result.collectAsState()
//
//    LaunchedEffect(Unit) {
//        while (true) {
//            currentTime.value = LocalDateTime.now()
//            delay(1000)
//        }
//    }
//    val tok = loginViewModel.getToken()?:""
//    Column(modifier = Modifier.padding(16.dp)) {
//        Text("欢迎，${viewModel.username}", style = MaterialTheme.typography.titleLarge)
//        var time = currentTime.value.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneId.of("Asia/Shanghai"))
////        Text("当前时间：${currentTime.value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))}")
//        Text("当前时间：${time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))}")
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Button(onClick = { viewModel.checkIn(type = 1, token = tok) }, modifier = Modifier.fillMaxWidth()) {
//            Text("上班打卡")
//        }
//        Button(onClick = { viewModel.checkIn(type = 2, token = tok) }, modifier = Modifier.fillMaxWidth()) {
//            Text("下班打卡")
//        }
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        when (checkInResult) {
//            is CheckInState.Success -> Text("打卡成功", color = Color.Green)
//            is CheckInState.Error -> Text("失败：${(checkInResult as CheckInState.Error).message}", color = Color.Red)
//            else -> {}
//        }
//    }
//}
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var companyCode by remember { mutableStateOf("elsbiz") }
    val loginState by viewModel.loginState.collectAsState()
  // 自动登录逻辑
    viewModel.autoLoginIfPossible()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier.align(Alignment.Center),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("企业打卡登录", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = companyCode,
                    onValueChange = { companyCode = it },
                    label = { Text("公司代码") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("用户名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),

                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { viewModel.login(username, password, companyCode) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("立即登录")
                }

                when (loginState) {
                    is LoginState.Success -> Text("登录成功！", color = Color.Green)
                    is LoginState.Error -> Text("登录失败: ${(loginState as LoginState.Error).message}", color = Color.Red)
                    else -> {}
                }
            }
        }
    }
}
@RequiresApi(Build.VERSION_CODES.O)
@Composable
//@Preview(showBackground = true)
fun CheckInScreen(viewModel: CheckInViewModel, loginViewModel: LoginViewModel) {
    val currentTime = remember { mutableStateOf(LocalDateTime.now()) }
    val checkInResult by viewModel.result.collectAsState()
    val username = viewModel.username
    val token = loginViewModel.getToken() ?: ""

    LaunchedEffect(Unit) {
        while (true) {
            currentTime.value = LocalDateTime.now()
            delay(1000)
        }
    }

    val beijingTime = currentTime.value
        .atZone(ZoneId.systemDefault())
        .withZoneSameInstant(ZoneId.of("Asia/Shanghai"))
    val formattedTime = beijingTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    val formattedDate = beijingTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

    val localTime = beijingTime.toLocalTime()

    // 打卡限制逻辑：允许 07:00~11:00 或 16:00~20:00
    val canCheckIn = localTime.isAfter(LocalTime.of(5, 0)) && localTime.isBefore(LocalTime.of(11, 0)) ||
            localTime.isAfter(LocalTime.of(18, 0)) && localTime.isBefore(LocalTime.of(23, 0))

    val checkInDisabledMessage = "不在时段内！"
    // 你可以自己根据时间或状态选择 type = 1 或 2
    var type = 1

    // 早于10 点就是上班打卡  ， 晚于 18：00 就是下班打卡
    type = if ( localTime.hour >= 18) 2 else 1
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("欢迎，$username", style = MaterialTheme.typography.titleMedium)

            Text(formattedDate, style = MaterialTheme.typography.titleMedium)
            Text(formattedTime, style = MaterialTheme.typography.displayLarge)

            // 圆形打卡按钮
            Button(
                onClick = {

                    viewModel.checkIn(type = type, token = token)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canCheckIn) Color(0xFF2196F3) else Color.LightGray,

//                    containerColor = Color(0xFF2196F3),
                    contentColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier.size(180.dp) // 圆形按钮
            ) {
                Text(if(type == 2 ) "下班打卡" else "上班打卡", style = MaterialTheme.typography.headlineSmall)
            }
            if (!canCheckIn) {
                Text(checkInDisabledMessage, color = Color.Gray)
            }

            when (checkInResult) {
                is CheckInState.Success -> Text("✅ 打卡成功", color = Color(0xFF4CAF50))
                is CheckInState.Error -> Text("❌ 打卡失败：${(checkInResult as CheckInState.Error).message}", color = Color.Red)
                else -> {}
            }
        }
    }
}