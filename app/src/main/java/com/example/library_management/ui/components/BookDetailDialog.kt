package com.example.library_management.ui.components

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import com.example.library_management.data.model.Book

@Composable
fun BookDetailDialog(
    book: Book?,
    onDismiss: () -> Unit,
    isFavorite: Boolean = false,
    isFavoriteLoading: Boolean = false,
    favoriteMessage: String? = null,
    onToggleFavorite: () -> Unit = {},
    isBorrowLoading: Boolean = false,
    onBorrow: () -> Unit = {}
) {
    if (book != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = book.title)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailBookCover(
                        coverImage = book.coverImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    Text(text = "Tác giả: ${book.author}")
                    Text(text = "Thể loại: ${book.category}")
                    Text(text = "Số lượng còn: ${book.quantity}")

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Mô tả:",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(text = book.description)

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nút mượn sách
                    Button(
                        onClick = onBorrow,
                        enabled = book.quantity > 0 && !isBorrowLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isBorrowLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (book.quantity > 0) {
                                    "Mượn sách"
                                } else {
                                    "Đã hết sách"
                                }
                            )
                        }
                    }

                    // Nút yêu thích
                    OutlinedButton(
                        onClick = onToggleFavorite,
                        enabled = !isFavoriteLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isFavoriteLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isFavorite) {
                                    "Bỏ khỏi yêu thích"
                                } else {
                                    "Thêm vào yêu thích"
                                }
                            )
                        }
                    }

                    favoriteMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
private fun DetailBookCover(
    coverImage: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val imageResId = remember(coverImage) {
        if (!coverImage.isNullOrBlank() &&
            !coverImage.startsWith("covers/")
        ) {
            context.resources.getIdentifier(
                coverImage,
                "drawable",
                context.packageName
            )
        } else {
            0
        }
    }

    when {
        // Ảnh được chọn từ Gallery
        coverImage?.startsWith("covers/") == true -> {
            AsyncImage(
                model = File(context.filesDir, coverImage),
                contentDescription = "Ảnh bìa sách",
                modifier = modifier,
                contentScale = ContentScale.Fit
            )
        }

        // Ảnh có sẵn trong drawable
        imageResId != 0 -> {
            Image(
                painter = painterResource(imageResId),
                contentDescription = "Ảnh bìa sách",
                modifier = modifier,
                contentScale = ContentScale.Fit
            )
        }

        // Chưa có ảnh
        else -> {
            Box(
                modifier = modifier.background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chưa có ảnh bìa",
                    color = Color(0xFF006C45)
                )
            }
        }
    }
}
