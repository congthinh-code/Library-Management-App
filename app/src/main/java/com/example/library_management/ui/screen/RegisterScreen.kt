package com.example.library_management.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.ui.viewmodel.AuthViewModel

/**
 * Màn hình sinh viên tự đăng ký tài khoản.
 */
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onBackToLogin: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var studentId by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var faculty by rememberSaveable { mutableStateOf("") }
    var className by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }

    // Không lưu mật khẩu vào saved state.
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val green = MaterialTheme.colorScheme.primary

    // Đăng ký xong thì quay lại màn hình đăng nhập.
    LaunchedEffect(uiState.registeredUsername) {
        if (uiState.registeredUsername != null) {
            onBackToLogin()
        }
    }

    val goBack = {
        // Không rời màn hình khi đang lưu dữ liệu.
        if (!uiState.isLoading) {
            authViewModel.clearError()
            onBackToLogin()
        }
    }

    BackHandler(onBack = goBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Đăng ký tài khoản",
            style = MaterialTheme.typography.headlineSmall,
            color = green
        )

        Text(
            text = "Dành cho sinh viên chưa có tài khoản Thư Viện Số.",
            style = MaterialTheme.typography.bodyMedium
        )

        RegisterTextField(
            value = studentId,
            onValueChange = {
                studentId = it
                authViewModel.clearError()
            },
            label = "Mã sinh viên"
        )

        RegisterTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                authViewModel.clearError()
            },
            label = "Họ và tên"
        )

        RegisterTextField(
            value = email,
            onValueChange = {
                email = it
                authViewModel.clearError()
            },
            label = "Email",
            keyboardType = KeyboardType.Email
        )

        RegisterTextField(
            value = faculty,
            onValueChange = {
                faculty = it
                authViewModel.clearError()
            },
            label = "Khoa"
        )

        RegisterTextField(
            value = className,
            onValueChange = {
                className = it
                authViewModel.clearError()
            },
            label = "Lớp"
        )

        RegisterTextField(
            value = username,
            onValueChange = {
                username = it
                authViewModel.clearError()
            },
            label = "Tên đăng nhập"
        )

        val passwordTransformation = if (passwordVisible)
            VisualTransformation.None
        else PasswordVisualTransformation()

        RegisterTextField(
            value = password,
            onValueChange = {
                password = it
                authViewModel.clearError()
            },
            label = "Mật khẩu (ít nhất 8 ký tự)",
            keyboardType = KeyboardType.Password,
            visualTransformation = passwordTransformation,
            trailingIcon = {
                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Text(if (passwordVisible) "Ẩn" else "Hiện")
                }
            }
        )

        RegisterTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                authViewModel.clearError()
            },
            label = "Xác nhận mật khẩu",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            visualTransformation = passwordTransformation
        )

        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                authViewModel.registerStudent(
                    user = UserEntity(
                        studentId = studentId,
                        fullName = fullName,
                        email = email,
                        faculty = faculty,
                        className = className,
                        avatarUrl = null
                    ),
                    username = username,
                    password = password,
                    confirmPassword = confirmPassword
                )
            },
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = green
            )
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Đăng ký")
            }
        }

        TextButton(
            onClick = goBack,
            enabled = !uiState.isLoading
        ) {
            Text("Đã có tài khoản? Đăng nhập")
        }
    }
}

@Composable
private fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}
