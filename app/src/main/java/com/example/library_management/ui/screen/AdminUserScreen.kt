
package com.example.library_management.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.ui.viewmodel.UserViewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.ui.viewmodel.AuthViewModel


@Composable
fun AdminUserScreen(
    userViewModel: UserViewModel
) {
    val uiState by userViewModel.uiState.collectAsState()

    val context = LocalContext.current

    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val authViewModel: AuthViewModel = viewModel(
        factory = appContainer.authViewModelFactory
    )

    val authUiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        // Tải lại để thấy sinh viên vừa tự đăng ký.
        userViewModel.loadUsers()
        authViewModel.loadStudentAccounts()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }
    var deletingUser by remember { mutableStateOf<UserEntity?>(null) }
    var selectedAccountUser by remember {
        mutableStateOf<UserEntity?>(null)
    }

    // Hiển thị thông báo thành công hoặc thất bại
    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearMessage()
        }

        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearError()
        }
    }

    LaunchedEffect(
        authUiState.successMessage,
        authUiState.errorMessage
    ) {
        authUiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearSuccessMessage()
        }

        authUiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearError()
        }
    }

    // Lọc danh sách sinh viên
    val filteredUsers = uiState.users.filter { user ->
        user.studentId.contains(searchQuery, ignoreCase = true) ||
                user.fullName.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp)
        ) {

            // Tiêu đề
            Text(
                text = "Quản lý sinh viên",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

// Nút thêm sinh viên
            Button(
                onClick = {
                    editingUser = null
                    showFormDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Thêm sinh viên")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ô tìm kiếm
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Tìm theo mã, họ tên hoặc email...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Tìm kiếm"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Số lượng sinh viên
            Text(
                text = "Danh sách sinh viên (${filteredUsers.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Đang tải dữ liệu...")
                    }
                }

                filteredUsers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "Chưa có sinh viên nào."
                            } else {
                                "Không tìm thấy sinh viên phù hợp."
                            },
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredUsers,
                            key = { it.studentId }
                        ) { user ->

                            UserCard(
                                user = user,
                                hasAccount = user.studentId in authUiState.studentAccountIds,
                                onCreateAccount = {
                                    selectedAccountUser = user
                                },
                                onEdit = {
                                    editingUser = user
                                    showFormDialog = true
                                },
                                onDelete = {
                                    deletingUser = user
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog thêm hoặc chỉnh sửa sinh viên
    if (showFormDialog) {
        UserFormDialog(
            user = editingUser,
            onDismiss = {
                showFormDialog = false
                editingUser = null
            },
            onSave = { user ->
                if (editingUser == null) {
                    userViewModel.insertUser(user)
                } else {
                    userViewModel.updateUser(user)
                }

                showFormDialog = false
                editingUser = null
            }
        )
    }

    // Dialog tạo tài khoản sinh viên
    selectedAccountUser?.let { user ->
        StudentAccountDialog(
            user = user,
            onDismiss = {
                selectedAccountUser = null
            },
            onCreate = { username, password, confirmPassword ->
                authViewModel.createStudentAccount(
                    studentId = user.studentId,
                    username = username,
                    password = password,
                    confirmPassword = confirmPassword
                )
            }
        )
    }

    // Dialog xác nhận xóa
    deletingUser?.let { user ->
        AlertDialog(
            onDismissRequest = {
                deletingUser = null
            },
            title = {
                Text("Xác nhận xóa sinh viên")
            },
            text = {
                Text(
                    "Bạn có chắc chắn muốn xóa sinh viên " +
                            "${user.fullName} (${user.studentId}) không?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        userViewModel.deleteUser(user)
                        deletingUser = null
                    }
                ) {
                    Text(
                        "Xóa",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingUser = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun UserCard(
    user: UserEntity,
    hasAccount: Boolean,
    onCreateAccount: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            UserInfoRow("Mã sinh viên", user.studentId)
            UserInfoRow("Email", user.email)
            UserInfoRow("Khoa", user.faculty)
            UserInfoRow("Lớp", user.className)

            Spacer(modifier = Modifier.height(8.dp))

            if (hasAccount) {
                Text(
                    text = "✓ Đã có tài khoản đăng nhập",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "Chưa có tài khoản đăng nhập",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (!hasAccount) {
                    OutlinedButton(
                        onClick = onCreateAccount,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Tạo tài khoản")
                    }

                    Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                }

                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Chỉnh sửa")
                }

                Spacer(modifier = Modifier.padding(horizontal = 4.dp))

                Button(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) {
                    Text("Xóa")
                }
            }
        }
    }
}

@Composable
private fun UserInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Text(
            text = "$label: ",
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = value,
            color = Color.Gray
        )
    }
}

@Composable
private fun UserFormDialog(
    user: UserEntity?,
    onDismiss: () -> Unit,
    onSave: (UserEntity) -> Unit
) {
    var studentId by remember(user) {
        mutableStateOf(user?.studentId ?: "")
    }

    var fullName by remember(user) {
        mutableStateOf(user?.fullName ?: "")
    }

    var email by remember(user) {
        mutableStateOf(user?.email ?: "")
    }

    var faculty by remember(user) {
        mutableStateOf(user?.faculty ?: "")
    }

    var className by remember(user) {
        mutableStateOf(user?.className ?: "")
    }

    var avatarUrl by remember(user) {
        mutableStateOf(user?.avatarUrl ?: "")
    }

    val isEditing = user != null

    val isValid = studentId.isNotBlank() &&
            fullName.isNotBlank() &&
            email.isNotBlank() &&
            faculty.isNotBlank() &&
            className.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isEditing) "Chỉnh sửa sinh viên"
                else "Thêm sinh viên"
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    label = { Text("Mã sinh viên") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    readOnly = isEditing
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Họ và tên") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = faculty,
                    onValueChange = { faculty = it },
                    label = { Text("Khoa") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Lớp") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = avatarUrl,
                    onValueChange = { avatarUrl = it },
                    label = { Text("Đường dẫn ảnh đại diện (không bắt buộc)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newUser = UserEntity(
                        studentId = studentId.trim(),
                        fullName = fullName.trim(),
                        email = email.trim(),
                        faculty = faculty.trim(),
                        className = className.trim(),
                        avatarUrl = avatarUrl.trim().ifBlank { null }
                    )

                    onSave(newUser)
                },
                enabled = isValid
            ) {
                Text(
                    "Lưu",
                    color = if (isValid) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}



@Composable
private fun StudentAccountDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onCreate: (
        username: String,
        password: String,
        confirmPassword: String
    ) -> Unit
) {
    var username by remember(user) {
        mutableStateOf(user.studentId)
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    // Xác định thông báo lỗi theo dữ liệu đang nhập.
    val validationMessage = when {
        username.isBlank() ->
            "Tên đăng nhập không được để trống."

        password.isNotEmpty() && password.length < 8 ->
            "Mật khẩu phải có ít nhất 8 ký tự."

        confirmPassword.isNotEmpty() && password != confirmPassword ->
            "Mật khẩu xác nhận không khớp."

        else -> null
    }

    val isValid = username.isNotBlank() &&
            password.length >= 8 &&
            confirmPassword.isNotBlank() &&
            password == confirmPassword

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tạo tài khoản sinh viên")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Sinh viên: ${user.fullName}",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text("Mã sinh viên: ${user.studentId}")

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Tên đăng nhập") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = username.isBlank()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = password.isNotEmpty() && password.length < 8
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận mật khẩu") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = confirmPassword.isNotEmpty() &&
                            password != confirmPassword
                )

                Text(
                    text = validationMessage
                        ?: "Mật khẩu phải có ít nhất 8 ký tự.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (validationMessage != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        Color.Gray
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onCreate(
                        username.trim(),
                        password,
                        confirmPassword
                    )
                    onDismiss()
                },
                enabled = isValid
            ) {
                Text(
                    "Tạo tài khoản",
                    color = if (isValid) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}


