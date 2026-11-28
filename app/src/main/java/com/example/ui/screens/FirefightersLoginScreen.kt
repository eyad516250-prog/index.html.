package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.model.FirefighterRole
import com.example.ui.FirefighterAuthUiState
import com.example.ui.components.LabelTagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.CalmOrangeContainer
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder
import com.example.ui.theme.UrgentRedContainer

@Composable
fun FirefightersLoginScreen(
    lang: AppLanguage,
    authState: FirefighterAuthUiState,
    onSignIn: (String) -> Unit,
    onClearFeedback: () -> Unit,
    onAddAllowlistEmail: (String, FirefighterRole) -> Boolean,
    onRemoveAllowlistEmail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var emailInput by remember { mutableStateOf("") }
    var allowlistExpanded by remember { mutableStateOf(false) }
    var adminEmailInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(FirefighterRole.FIREFIGHTER) }
    var adminInputError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = CalmOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = tr(lang, "رجال الإطفاء", "Firefighters"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "الدخول مقتصر على الحسابات المدرجة في قائمة السماح الإدارية لفرق الإطفاء فقط.",
                                "Access is restricted to firefighter team emails registered in the admin allowlist."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Surface(
                            color = NavyContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "الخصوصية: لا تُعرض بيانات رجال الإطفاء أو قراءات الساعة للعامة أو لحسابات الشركات.",
                                        "Privacy: firefighter profiles and watch readings are isolated from Citizen and Companies accounts."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                        }

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                onClearFeedback()
                            },
                            label = { Text(tr(lang, "البريد الإلكتروني المصرح به", "Authorized Email")) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                    tint = NavyPrimary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("firefighters_email_input")
                        )

                        if (authState.invalidEmailFormat) {
                            Text(
                                text = tr(
                                    lang,
                                    "يرجى إدخال صيغة بريد إلكتروني صحيحة.",
                                    "Please enter a valid email address format."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmOrange
                            )
                        }

                        if (authState.accessDeniedMessage) {
                            Surface(
                                color = UrgentRedContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, UrgentRedBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("firefighters_access_denied")
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "هذا البريد الإلكتروني غير مدرج في قائمة السماح وليس لديه صلاحية الدخول.",
                                        "This email address is not on the allowlist and does not have access permission."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = UrgentRed,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onSignIn(emailInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("firefighters_signin_button")
                        ) {
                            Text(
                                text = tr(lang, "دخول فريق الإطفاء", "Sign In to Firefighters Portal"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Admin-configurable allowlist panel (empty by default, zero invented emails)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TextButton(
                            onClick = { allowlistExpanded = !allowlistExpanded },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("firefighters_toggle_allowlist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    lang,
                                    "لوحة الإدارة: قائمة سماح رجال الإطفاء والصلاحيات",
                                    "Admin Panel: Firefighters Allowlist & Permissions"
                                ),
                                color = NavyPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (allowlistExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                        }

                        AnimatedVisibility(visible = allowlistExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = adminEmailInput,
                                    onValueChange = {
                                        adminEmailInput = it
                                        adminInputError = false
                                    },
                                    label = { Text(tr(lang, "إضافة بريد مصرح به", "Add Authorized Email")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("firefighters_admin_email_input")
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = selectedRole == FirefighterRole.FIREFIGHTER,
                                        onClick = { selectedRole = FirefighterRole.FIREFIGHTER },
                                        label = { Text(tr(lang, "رجل إطفاء", "Firefighter")) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NavyPrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                    FilterChip(
                                        selected = selectedRole == FirefighterRole.SUPERVISOR,
                                        onClick = { selectedRole = FirefighterRole.SUPERVISOR },
                                        label = { Text(tr(lang, "مشرف / صلاحية تعديل كاملة", "Supervisor / Full Edit")) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CalmOrange,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }

                                if (adminInputError) {
                                    Text(
                                        text = tr(lang, "يرجى إدخال بريد إلكتروني صحيح.", "Enter a valid email address."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CalmOrange
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val ok = onAddAllowlistEmail(adminEmailInput, selectedRole)
                                        if (ok) {
                                            adminEmailInput = ""
                                            adminInputError = false
                                        } else {
                                            adminInputError = true
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("firefighters_admin_add_button")
                                ) {
                                    Text(tr(lang, "إضافة إلى قائمة السماح", "Add to Allowlist"), color = NavyPrimary)
                                }

                                HorizontalDivider(color = BorderHairline)

                                if (authState.allowlist.isEmpty()) {
                                    Text(
                                        text = tr(
                                            lang,
                                            "قائمة السماح فارغة حاليًا.",
                                            "The allowlist is currently empty."
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                } else {
                                    authState.allowlist.sorted().forEach { allowed ->
                                        val isSup = authState.supervisorEmails.contains(allowed)
                                        Surface(
                                            color = LightBackground,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BorderHairline),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = allowed,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = NavyPrimary
                                                    )
                                                    LabelTagChip(
                                                        text = if (isSup) {
                                                            tr(lang, "مشرف", "Supervisor")
                                                        } else {
                                                            tr(lang, "رجل إطفاء", "Firefighter")
                                                        },
                                                        containerColor = if (isSup) CalmOrangeContainer else SurfaceMuted,
                                                        contentColor = if (isSup) CalmOrange else TextMuted
                                                    )
                                                }
                                                IconButton(onClick = { onRemoveAllowlistEmail(allowed) }) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DeleteOutline,
                                                        contentDescription = tr(lang, "إزالة", "Remove"),
                                                        tint = TextMuted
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
        }
    }
}
