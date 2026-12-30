
package com.example.library_management.ui.components

import androidx.compose.material3.MaterialTheme
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.library_management.data.model.Book

@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ảnh bìa sách và icon yêu thích
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                BookCover(
                    coverImage = book.coverImage,
                    modifier = Modifier.fillMaxSize()
                )

                // Nhãn thể loại
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(
                            horizontal = 6.dp,
                            vertical = 2.dp
                        )
                ) {
                    Text(
                        text = book.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF006C45)
                    )
                }

                // Nút yêu thích
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (isFavorite) {
                            "Bỏ khỏi yêu thích"
                        } else {
                            "Thêm vào yêu thích"
                        },
                        tint = if (isFavorite) {
                            Color.Red
                        } else {
                            Color.Gray
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Tên sách
            Text(
                text = book.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Tác giả
            Text(
                text = book.author,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Số lượng sách
            Text(
                text = if (book.quantity > 0) {
                    "Còn ${book.quantity} bản"
                } else {
                    "Hết sách"
                },
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun BookCover(
    coverImage: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Kiểm tra ảnh có sẵn trong drawable
    val imageResId = remember(coverImage) {
        if (
            !coverImage.isNullOrBlank() &&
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
            val imageFile = File(
                context.filesDir,
                coverImage
            )

            AsyncImage(
                model = imageFile,
                contentDescription = "Ảnh bìa sách",
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }

        // Ảnh có sẵn trong drawable
        imageResId != 0 -> {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = "Ảnh bìa sách",
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }

        // Không có ảnh
        else -> {
            Box(
                modifier = modifier.background(
                    Color(0xFFE8F5E9)
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chưa có ảnh bìa",
                    color = Color(0xFF006C45),
                    fontSize = 12.sp
                )
            }
        }
    }
}
