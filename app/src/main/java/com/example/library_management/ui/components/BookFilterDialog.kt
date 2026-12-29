
package com.example.library_management.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class BookSortOrder {
    NAME_ASC,
    NAME_DESC
}

@Composable
fun BookFilterDialog(
    categories: List<String>,
    selectedCategory: String,
    onlyAvailable: Boolean,
    sortOrder: BookSortOrder,
    onDismiss: () -> Unit,
    onApply: (
        category: String,
        onlyAvailable: Boolean,
        sortOrder: BookSortOrder
    ) -> Unit
) {
    var draftCategory by remember(selectedCategory) {
        mutableStateOf(selectedCategory)
    }

    var draftOnlyAvailable by remember(onlyAvailable) {
        mutableStateOf(onlyAvailable)
    }

    var draftSortOrder by remember(sortOrder) {
        mutableStateOf(sortOrder)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Bộ lọc sách",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Thể loại",
                    style = MaterialTheme.typography.titleSmall
                )

                Column {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = draftCategory,
                            modifier = Modifier.weight(1f)
                        )
                        Text("⌄")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = {
                                    Text(category)
                                },
                                onClick = {
                                    draftCategory = category
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            draftOnlyAvailable = !draftOnlyAvailable
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = draftOnlyAvailable,
                        onCheckedChange = {
                            draftOnlyAvailable = it
                        }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text("Chỉ hiển thị sách còn hàng")
                }

                Text(
                    text = "Sắp xếp theo tên",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            draftSortOrder = BookSortOrder.NAME_ASC
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = draftSortOrder == BookSortOrder.NAME_ASC,
                        onClick = {
                            draftSortOrder = BookSortOrder.NAME_ASC
                        }
                    )
                    Text("A – Z")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            draftSortOrder = BookSortOrder.NAME_DESC
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = draftSortOrder == BookSortOrder.NAME_DESC,
                        onClick = {
                            draftSortOrder = BookSortOrder.NAME_DESC
                        }
                    )
                    Text("Z – A")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        draftCategory,
                        draftOnlyAvailable,
                        draftSortOrder
                    )
                }
            ) {
                Text("Áp dụng")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        draftCategory = "Tất cả"
                        draftOnlyAvailable = false
                        draftSortOrder = BookSortOrder.NAME_ASC
                    }
                ) {
                    Text("Đặt lại")
                }

                TextButton(onClick = onDismiss) {
                    Text("Hủy")
                }
            }
        }
    )
}
