
package com.example.library_management.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.library_management.ui.viewmodel.BookSearchCriteria

@Composable
fun SearchBarComponent(
    searchText: String,
    onSearchTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    onFilterClick: () -> Unit = {},
    searchCriteria: BookSearchCriteria = BookSearchCriteria.TITLE,
    onSearchCriteriaChanged: (BookSearchCriteria) -> Unit = {}
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val criteriaLabel = when (searchCriteria) {
        BookSearchCriteria.TITLE -> "Tên sách"
        BookSearchCriteria.AUTHOR -> "Tác giả"
        BookSearchCriteria.CATEGORY -> "Thể loại"
    }

    val placeholderText = when (searchCriteria) {
        BookSearchCriteria.TITLE -> "Nhập tên sách..."
        BookSearchCriteria.AUTHOR -> "Nhập tên tác giả..."
        BookSearchCriteria.CATEGORY -> "Nhập tên thể loại..."
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RoundedCornerShape(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 10.dp,
                    vertical = 8.dp
                ),
                modifier = Modifier.height(56.dp)
            ) {
                Text(
                    text = criteriaLabel,
                    fontSize = 12.sp,
                    maxLines = 1
                )

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Chọn tiêu chí",
                    modifier = Modifier.height(20.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Tên sách") },
                    onClick = {
                        onSearchCriteriaChanged(BookSearchCriteria.TITLE)
                        expanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("Tác giả") },
                    onClick = {
                        onSearchCriteriaChanged(BookSearchCriteria.AUTHOR)
                        expanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("Thể loại") },
                    onClick = {
                        onSearchCriteriaChanged(BookSearchCriteria.CATEGORY)
                        expanded = false
                    }
                )
            }
        }

        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchTextChanged,
            placeholder = {
                Text(
                    text = placeholderText,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Tìm kiếm",
                    tint = Color.Gray
                )
            },
            trailingIcon = {
                IconButton(onClick = onFilterClick) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Bộ lọc",
                        tint = Color.Gray
                    )
                }
            },
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
        )
    }
}
