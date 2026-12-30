package com.example.library_management.ui.screen

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import java.io.File
import com.example.library_management.data.local.storage.AvatarStorage
import com.example.library_management.data.local.entity.UserEntity

@Composable
fun EditProfileDialog(
    user: UserEntity,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (UserEntity) -> Unit
) {
    var fullName by remember(user.studentId) {
        mutableStateOf(user.fullName)
    }

    var email by remember(user.studentId) {
        mutableStateOf(user.email)
    }

    var faculty by remember(user.studentId) {
        mutableStateOf(user.faculty)
    }

    var className by remember(user.studentId) {
        mutableStateOf(user.className)
    }

    val context = LocalContext.current

    var selectedAvatarUri by remember(user.studentId) {
        mutableStateOf<Uri?>(null)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val scope = rememberCoroutineScope()

    var isSavingAvatar by remember {
        mutableStateOf(false)
    }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        // uri là null khi người dùng hủy chọn ảnh, giữ nguyên ảnh đang có.
        if (uri != null) {
            selectedAvatarUri = uri
            errorMessage = null
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
        title = {
            Text("Chỉnh sửa hồ sơ")
        },
        text = {
            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val avatarModel = selectedAvatarUri
                        ?: user.avatarUrl?.let {
                            File(context.filesDir, it)
                        }

                    AsyncImage(
                        model = avatarModel,
                        contentDescription = "Ảnh đại diện",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch("image/*")
                        }
                    ) {
                        Text("Chọn ảnh đại diện")
                    }
                }

                OutlinedTextField(
                    value = user.studentId,
                    onValueChange = {},
                    label = { Text("Mã sinh viên") },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        errorMessage = null
                    },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = faculty,
                    onValueChange = {
                        faculty = it
                        errorMessage = null
                    },
                    label = { Text("Khoa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = className,
                    onValueChange = {
                        className = it
                        errorMessage = null
                    },
                    label = { Text("Lớp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = androidx.compose.material3.MaterialTheme
                            .colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading && !isSavingAvatar,
                onClick = {
                    val name = fullName.trim()
                    val mail = email.trim()
                    val department = faculty.trim()
                    val classValue = className.trim()

                    if (
                        name.isEmpty() ||
                        mail.isEmpty() ||
                        department.isEmpty() ||
                        classValue.isEmpty()
                    ) {
                        errorMessage = "Vui lòng nhập đầy đủ thông tin."
                        return@Button
                    }

                    if (!android.util.Patterns.EMAIL_ADDRESS
                            .matcher(mail).matches()
                    ) {
                        errorMessage = "Email không hợp lệ."
                        return@Button
                    }

                    scope.launch {
                        isSavingAvatar = true

                        val avatarPath = try {
                            selectedAvatarUri?.let { uri ->
                                withContext(Dispatchers.IO) {
                                    AvatarStorage.saveAvatar(context, uri)
                                }
                            } ?: user.avatarUrl
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: IllegalArgumentException) {
                            // Ảnh không hợp lệ hoặc quá lớn.
                            errorMessage = e.message
                            isSavingAvatar = false
                            return@launch
                        } catch (e: Exception) {
                            errorMessage = "Không thể lưu ảnh đại diện. Vui lòng thử lại."
                            isSavingAvatar = false
                            return@launch
                        }

                        onSave(
                            user.copy(
                                fullName = name,
                                email = mail,
                                faculty = department,
                                className = classValue,
                                avatarUrl = avatarPath
                            )
                        )

                        onDismiss()
                    }
                }
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text("Lưu thay đổi")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isLoading,
                onClick = onDismiss
            ) {
                Text("Hủy")
            }
        }
    )
}
