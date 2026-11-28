package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.tr
import com.example.ui.OwnerAuthUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalmOrange
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedBorder
import com.example.ui.theme.UrgentRedContainer

@Composable
fun CompaniesLoginScreen(
    lang: AppLanguage,
    authState: OwnerAuthUiState,
    onSignIn: (email: String, password: String) -> Unit,
    onConfigureInitialPassword: (email: String, password: String, confirm: String) -> Unit,
    onClearErrors: () -> Unit,
    modifier: Modifier = Modifier
) {
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = {
                Text(
                    text = tr(lang, "استعادة كلمة المرور", "Password Recovery"),
                    color = NavyPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        lang,
                        "تتطلب استعادة كلمة المرور عبر البريد الإلكتروني ربط المصادقة السحابية (Firebase Auth). في الوضع المحلي الحالي، يتم التحقق من كلمة مرور صاحب المنشأة المحفوظة بأمان على الجهاز.",
                        "Email-based password recovery requires cloud authentication (Firebase Auth). In the current local security mode, access is verified against the owner password stored securely on this device."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text(tr(lang, "حسنًا", "OK"), color = NavyPrimary)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 560.dp)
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
                                imageVector = Icons.Outlined.Factory,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = tr(lang, "الشركات والمصانع", "Companies & Factories"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "الدخول مقتصر على أصحاب المنشآت المصرح لهم فقط.",
                                "Access is restricted to authorized facility owners only."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                onClearErrors()
                            },
                            label = { Text(tr(lang, "البريد الإلكتروني", "Email Address")) },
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
                                .testTag("companies_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it
                                onClearErrors()
                            },
                            label = {
                                Text(
                                    if (authState.hasConfiguredPassword) {
                                        tr(lang, "كلمة المرور", "Password")
                                    } else {
                                        tr(lang, "تعيين كلمة مرور المالك (8 أحرف على الأقل)", "Set Owner Password (min 8 chars)")
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = NavyPrimary
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = tr(lang, "إظهار أو إخفاء كلمة المرور", "Toggle password visibility"),
                                        tint = NavyPrimary
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("companies_password_input")
                        )

                        if (!authState.hasConfiguredPassword) {
                            OutlinedTextField(
                                value = confirmPasswordInput,
                                onValueChange = {
                                    confirmPasswordInput = it
                                    onClearErrors()
                                },
                                label = { Text(tr(lang, "تأكيد كلمة المرور", "Confirm Password")) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = NavyPrimary
                                    )
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("companies_confirm_password_input")
                            )
                        }

                        if (authState.invalidEmailFormatError) {
                            Text(
                                text = tr(lang, "يرجى إدخال بريد إلكتروني صحيح.", "Please enter a valid email address."),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmOrange
                            )
                        }

                        if (authState.unauthorizedEmailError) {
                            Surface(
                                color = UrgentRedContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, UrgentRedBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("companies_unauthorized_error")
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "هذا الحساب غير مخوّل للوصول إلى لوحة الشركات والمصانع.",
                                        "This account is not authorized to access Companies & Factories."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = UrgentRed,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (authState.invalidCredentialsError) {
                            Surface(
                                color = SurfaceMuted,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "بيانات الدخول غير صحيحة. يرجى التحقق من البريد الإلكتروني وكلمة المرور.",
                                        "Invalid credentials. Please verify your email and password."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (authState.passwordTooShortError) {
                            Text(
                                text = tr(
                                    lang,
                                    "يجب أن تتكون كلمة المرور من 8 أحرف على الأقل.",
                                    "Password must be at least 8 characters."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmOrange
                            )
                        }

                        if (authState.passwordsMismatchError) {
                            Text(
                                text = tr(
                                    lang,
                                    "كلمتا المرور غير متطابقتين.",
                                    "Passwords do not match."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmOrange
                            )
                        }

                        Button(
                            onClick = {
                                if (authState.hasConfiguredPassword) {
                                    onSignIn(emailInput, passwordInput)
                                } else {
                                    onConfigureInitialPassword(emailInput, passwordInput, confirmPasswordInput)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("companies_login_submit_button")
                        ) {
                            Text(
                                text = if (authState.hasConfiguredPassword) {
                                    tr(lang, "تسجيل الدخول", "Sign In")
                                } else {
                                    tr(lang, "حفظ كلمة المرور والدخول", "Save Password & Sign In")
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showForgotDialog = true },
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text(
                                    text = tr(lang, "نسيت كلمة المرور؟", "Forgot password?"),
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
