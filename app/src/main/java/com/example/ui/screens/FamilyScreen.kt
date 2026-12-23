package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConstants
import com.example.data.ExpenseModes
import com.example.data.FormatUtils
import com.example.data.local.MemberEntity
import com.example.ui.HomeExpensesUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ForestPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SageSecondary

@Composable
fun FamilyScreen(
    uiState: HomeExpensesUiState,
    onSwitchToFamilyMode: () -> Unit,
    onSaveFamilyName: (String) -> Unit,
    onAddMember: (name: String, relation: String) -> Unit,
    onUpdateMember: (MemberEntity, name: String, relation: String) -> Unit,
    onDeleteMember: (MemberEntity) -> Unit
) {
    var showFamilyDialog by remember { mutableStateOf(false) }
    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<MemberEntity?>(null) }
    var deletingMember by remember { mutableStateOf<MemberEntity?>(null) }

    val family = uiState.family
    val familyTotal = remember(uiState.allExpenses) {
        uiState.allExpenses.filter { it.mode == ExpenseModes.FAMILY }.sumOf { it.amount }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Family Manager",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "All members managed locally on this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    if (family != null) {
                        Button(
                            onClick = {
                                editingMember = null
                                showMemberDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_member_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add")
                        }
                    }
                }
            }

            // Banner if currently in Single Mode
            if (uiState.activeMode != ExpenseModes.FAMILY) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SageSecondary,
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "You are in Single Mode. Switch to track family expenses.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = onSwitchToFamilyMode) {
                                Text("Switch")
                            }
                        }
                    }
                }
            }

            if (family == null) {
                item {
                    EmptyStateCard(
                        title = "Create Your Family Group",
                        subtitle = "Set a family name and add members like Spouse, Father, Mother, or Children to track member-wise expenses.",
                        actionLabel = "Create Family",
                        onAction = { showFamilyDialog = true }
                    )
                }
            } else {
                // Family Header Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, HairlineOutline),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(SageSecondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = ForestPrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = family.familyName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${uiState.members.size} member(s) • Total ${FormatUtils.formatRupee(familyTotal)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { showFamilyDialog = true },
                                    modifier = Modifier.testTag("edit_family_name_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit family name",
                                        tint = ForestPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Family Members",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                }

                if (uiState.members.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No members added yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                                Button(
                                    onClick = {
                                        editingMember = null
                                        showMemberDialog = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add First Member")
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.members, key = { it.id }) { member ->
                        val total = uiState.memberTotalAllTime(member.id)
                        val count = uiState.memberExpenseCount(member.id)
                        val share = if (familyTotal > 0.0) (total / familyTotal).toFloat() else 0f

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_card_${member.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(SageSecondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ForestPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "${member.relation} • $count expense(s)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                    Text(
                                        text = FormatUtils.formatRupee(total),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ForestPrimary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { share },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = ForestPrimary,
                                    trackColor = SageSecondary,
                                    strokeCap = StrokeCap.Round
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${(share * 100).toInt()}% of family spending",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingMember = member
                                                showMemberDialog = true
                                            },
                                            modifier = Modifier.testTag("edit_member_${member.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = stringResource(R.string.cd_edit),
                                                tint = ForestPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { deletingMember = member },
                                            modifier = Modifier.testTag("delete_member_${member.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = stringResource(R.string.cd_delete),
                                                tint = DangerRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFamilyDialog) {
        FamilyNameDialog(
            initialName = family?.familyName ?: "",
            onSave = { name ->
                onSaveFamilyName(name)
                showFamilyDialog = false
            },
            onDismiss = { showFamilyDialog = false }
        )
    }

    if (showMemberDialog) {
        MemberEditorDialog(
            existing = editingMember,
            onSave = { name, relation ->
                if (editingMember == null) {
                    onAddMember(name, relation)
                } else {
                    onUpdateMember(editingMember!!, name, relation)
                }
                showMemberDialog = false
                editingMember = null
            },
            onDismiss = {
                showMemberDialog = false
                editingMember = null
            }
        )
    }

    deletingMember?.let { member ->
        ConfirmDeleteDialog(
            title = "Remove Member?",
            message = "Remove ${member.name} from the family? Their past expense records will safely remain in Family Mode history.",
            confirmLabel = "Remove",
            onConfirm = {
                onDeleteMember(member)
                deletingMember = null
            },
            onDismiss = { deletingMember = null }
        )
    }
}

@Composable
private fun FamilyNameDialog(
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = if (initialName.isEmpty()) "Create Family" else "Rename Family",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Family Name") },
                    placeholder = { Text("e.g., Sharma Family") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_name_input")
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.length < 2) error = "Enter a valid family name."
                    else onSave(clean)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_family_name_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberEditorDialog(
    existing: MemberEntity?,
    onSave: (name: String, relation: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var relation by remember { mutableStateOf(existing?.relation ?: "Spouse") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = if (existing == null) "Add Family Member" else "Edit Member",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Member Name") },
                    placeholder = { Text("e.g., Priya") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )
                Text("Relation", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppConstants.DEFAULT_RELATIONS.forEach { rel ->
                        val selected = relation == rel
                        Surface(
                            onClick = { relation = rel },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else SageSecondary,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (selected) Color.White else InkPrimary
                                )
                            }
                        }
                    }
                }
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.length < 2) error = "Enter member name."
                    else onSave(cleanName, relation)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_member_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
