
package com.example.library_management.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    borrowMessage: String? = null,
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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

                    borrowMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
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
