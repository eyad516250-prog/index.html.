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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.model.LockedSectionAuthState
import com.example.model.PortalSection
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun LockedSectionScreen(
    section: PortalSection,
    lang: AppLanguage,
    authState: LockedSectionAuthState,
    onAttemptSignIn: (String) -> Unit,
    onSignOut: () -> Unit,
    onClearFeedback: () -> Unit,
    onAddAllowlistEmail: (String) -> Boolean,
    onRemoveAllowlistEmail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionTitle = when (section) {
        PortalSection.COMPANIES -> tr(lang, "الشركات والمصانع", "Companies & Factories")
        PortalSection.FIREFIGHTERS -> tr(lang, "رجال الإطفاء", "Firefighters")
        PortalSection.CITIZEN -> tr(lang, "المواطن", "Citizen")
    }

    if (authState.signedInEmail != null) {
        AuthorizedEmptySectionView(
            sectionTitle = sectionTitle,
            signedInEmail = authState.signedInEmail,
            lang = lang,
            onSignOut = onSignOut,
            modifier = modifier
        )
        return
    }

    var emailInput by remember(section) { mutableStateOf("") }
    var allowlistExpanded by remember(section) { mutableStateOf(false) }
    var adminEmailInput by remember(section) { mutableStateOf("") }
    var adminInputError by remember(section) { mutableStateOf(false) }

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
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "تسجيل الدخول متاح فقط للعناوين المدرجة في قائمة البريد المصرح بها من لوحة الإدارة.",
                                "Access is restricted to email addresses listed in the admin-configured allowlist."
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                onClearFeedback()
                            },
                            label = { Text(tr(lang, "البريد الإلكتروني", "Email Address")) },
                            placeholder = { Text(tr(lang, "أدخل البريد الإلكتروني المصرح به", "Enter authorized email")) },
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
                                .testTag("locked_email_input")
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
                                color = SurfaceMuted,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("access_denied_banner")
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "عذرًا، هذا البريد الإلكتروني غير مصرح له بالدخول إلى هذا القسم.",
                                        "Sorry, this email address does not have permission to access this section."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onAttemptSignIn(emailInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("locked_signin_button")
                        ) {
                            Text(
                                text = tr(lang, "تسجيل الدخول", "Sign In"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Admin Allowlist Management Panel (empty by default, no fabricated emails)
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
                                .testTag("toggle_allowlist_setup_button")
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
                                    "لوحة الإدارة: قائمة العناوين المصرح بها",
                                    "Admin Panel: Authorized Email Allowlist"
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
                                    label = { Text(tr(lang, "إضافة بريد إلكتروني مصرح به", "Add Authorized Email")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (adminInputError) {
                                    Text(
                                        text = tr(lang, "يرجى إدخال بريد إلكتروني صحيح.", "Enter a valid email address."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CalmOrange
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val ok = onAddAllowlistEmail(adminEmailInput)
                                        if (ok) {
                                            adminEmailInput = ""
                                            adminInputError = false
                                        } else {
                                            adminInputError = true
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(tr(lang, "إضافة إلى القائمة", "Add to Allowlist"), color = NavyPrimary)
                                }

                                HorizontalDivider(color = BorderHairline)

                                if (authState.allowlist.isEmpty()) {
                                    Text(
                                        text = tr(
                                            lang,
                                            "القائمة فارغة حاليًا.",
                                            "The allowlist is currently empty."
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                } else {
                                    authState.allowlist.sorted().forEach { allowed ->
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
                                                Text(
                                                    text = allowed,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = NavyPrimary
                                                )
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

@Composable
private fun AuthorizedEmptySectionView(
    sectionTitle: String,
    signedInEmail: String,
    lang: AppLanguage,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                Text(
                    text = signedInEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(lang, "تسجيل الخروج", "Sign Out"), color = NavyPrimary)
                }
            }
        }
    }
}
