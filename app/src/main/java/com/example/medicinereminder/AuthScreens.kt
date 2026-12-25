
package com.example.medicinereminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.draw.rotate

private val AuthBackground = Color(0xFFF5F4EF)
private val AuthTeal = Color(0xFF105C65)
private val AuthDark = Color(0xFF243431)
private val AuthMuted = Color(0xFF666B68)
private val AuthBorder = Color(0xFFD5D7D2)

private enum class AuthPage {
    SignIn, CreateAccount, ForgotPassword
}

@Composable
fun AuthScreens(
    onAuthenticated: () -> Unit = {}
) {
    var page by remember { mutableStateOf(AuthPage.SignIn) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AuthBackground
    ) {
        when (page) {
            AuthPage.SignIn -> SignInScreen(
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                showPassword = showPassword,
                onTogglePassword = {
                    showPassword = !showPassword
                },
                message = message,
                onSignIn = {
                    if (email.isBlank() || password.isBlank()) {
                        message = "Enter your email and password."
                    } else {
                        message = "Signing in..."

                        FirebaseAuth.getInstance()
                            .signInWithEmailAndPassword(
                                email.trim(),
                                password
                            )
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    message = ""
                                    onAuthenticated()
                                } else {
                                    message = task.exception?.localizedMessage
                                        ?: "Sign in failed. Please try again."
                                }
                            }
                    }
                },
                onForgotPassword = {
                    message = ""
                    page = AuthPage.ForgotPassword
                },
                onCreateAccount = {
                    message = ""
                    page = AuthPage.CreateAccount
                }
            )

            AuthPage.CreateAccount -> CreateAccountScreen(
                fullName = fullName,
                onFullNameChange = { fullName = it },
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                showPassword = showPassword,
                onTogglePassword = {
                    showPassword = !showPassword
                },
                acceptedTerms = acceptedTerms,
                onAcceptedTermsChange = { acceptedTerms = it },
                message = message,
                onBack = {
                    message = ""
                    page = AuthPage.SignIn
                },
                onCreateAccount = {
                    when {
                        fullName.isBlank() -> {
                            message = "Please enter your full name."
                        }

                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email.trim()).matches() -> {
                            message = "Please enter a valid email address."
                        }

                        password.length < 8 -> {
                            message = "Password must be at least 8 characters."
                        }

                        !acceptedTerms -> {
                            message = "Please accept the Terms and Privacy Policy."
                        }

                        else -> {
                            message = "Creating account..."

                            FirebaseAuth.getInstance()
                                .createUserWithEmailAndPassword(
                                    email.trim(),
                                    password
                                )
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        message = ""
                                        onAuthenticated()
                                    } else {
                                        message = task.exception?.localizedMessage
                                            ?: "Account creation failed."
                                    }
                                }
                        }
                    }
                },
                onSignIn = {
                    message = ""
                    page = AuthPage.SignIn
                }
            )

            AuthPage.ForgotPassword -> ForgotPasswordScreen(
                email = email,
                onEmailChange = { email = it },
                message = message,
                onBack = {
                    message = ""
                    page = AuthPage.SignIn
                },
                onReset = {
                    if (
                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email.trim()).matches()
                    ) {
                        message = "Please enter a valid email address."
                    } else {
                        message = "Sending password reset email..."

                        FirebaseAuth.getInstance()
                            .sendPasswordResetEmail(email.trim())
                            .addOnCompleteListener { task ->
                                message = if (task.isSuccessful) {
                                    "Password reset email sent. Check your inbox."
                                } else {
                                    task.exception?.localizedMessage
                                        ?: "Unable to send password reset email."
                                }
                            }
                    }
                }
            )
        }
    }
}


@Composable
private fun AuthLogo() {
    Box(
        modifier = Modifier
            .size(58.dp)
            .background(AuthTeal, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .rotate(-45f)
                .size(width = 30.dp, height = 19.dp)
                .background(Color.White, RoundedCornerShape(20.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(width = 15.dp, height = 19.dp)
                    .background(
                        Color(0xFFF3AB50),
                        RoundedCornerShape(
                            topStart = 3.dp,
                            topEnd = 20.dp,
                            bottomEnd = 20.dp,
                            bottomStart = 3.dp
                        )
                    )
            )
        }
    }
}


@Composable
private fun AuthHeading(title: String, subtitle: String) {
    Text(
        text = title,
        fontSize = 32.sp,
        lineHeight = 39.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        color = AuthDark
    )
    Spacer(Modifier.height(5.dp))
    Text(
        text = subtitle,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = AuthMuted
    )
}

@Composable
private fun AuthLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = AuthMuted
    )
    Spacer(Modifier.height(5.dp))
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation =
        VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        textStyle = androidx.compose.ui.text.TextStyle(
            color = Color(0xFF243431),
            fontSize = 14.sp
        ),
        placeholder = {
            Text(placeholder, fontSize = 14.sp, color = AuthMuted)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        trailingIcon = trailing,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthTeal,
            unfocusedBorderColor = AuthBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = AuthTeal
        )
    )
}

@Composable
private fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthTeal,
            contentColor = Color.White
        )
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AuthLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = AuthTeal,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun AuthMessage(message: String) {
    if (message.isNotBlank()) {
        Text(
            text = message,
            color = AuthTeal,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun SignInScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    message: String,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onCreateAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(40.dp))
            AuthLogo()
            Spacer(Modifier.height(24.dp))

            AuthHeading(
                "Welcome back",
                "Sign in to see today's doses and keep your reminders in sync."
            )

            Spacer(Modifier.height(28.dp))
            AuthLabel("Email")
            AuthTextField(
                value = email,
                onValueChange = onEmailChange,
                placeholder = "you@example.com",
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthLabel("Password")
                AuthLink("Forgot password?", onForgotPassword)
            }

            AuthTextField(
                value = password,
                onValueChange = onPasswordChange,
                placeholder = "Enter your password",
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailing = {
                    Text(
                        if (showPassword) "Hide" else "Show",
                        modifier = Modifier
                            .clickable(onClick = onTogglePassword)
                            .padding(horizontal = 8.dp),
                        color = AuthTeal,
                        fontSize = 12.sp
                    )
                }
            )

            Spacer(Modifier.height(20.dp))
            AuthPrimaryButton("Sign in", onSignIn)
            Spacer(Modifier.height(12.dp))
            AuthMessage(message)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("New here? ", color = AuthMuted, fontSize = 13.sp)
            AuthLink("Create an account", onCreateAccount)
        }
    }
}

@Composable
private fun CreateAccountScreen(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    acceptedTerms: Boolean,
    onAcceptedTermsChange: (Boolean) -> Unit,
    message: String,
    onBack: () -> Unit,
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                "‹",
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(bottom = 8.dp),
                fontSize = 36.sp,
                color = AuthTeal
            )

            AuthLogo()
            Spacer(Modifier.height(18.dp))

            AuthHeading(
                "Create your account",
                "Create an account to manage your medicine reminders."
            )

            Spacer(Modifier.height(20.dp))
            AuthLabel("Full name")
            AuthTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                placeholder = "Your name"
            )

            Spacer(Modifier.height(12.dp))
            AuthLabel("Email")
            AuthTextField(
                value = email,
                onValueChange = onEmailChange,
                placeholder = "you@example.com",
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(12.dp))
            AuthLabel("Password")
            AuthTextField(
                value = password,
                onValueChange = onPasswordChange,
                placeholder = "At least 8 characters",
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailing = {
                    Text(
                        if (showPassword) "Hide" else "Show",
                        modifier = Modifier
                            .clickable(onClick = onTogglePassword)
                            .padding(horizontal = 8.dp),
                        color = AuthTeal,
                        fontSize = 12.sp
                    )
                }
            )

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = onAcceptedTermsChange,
                    colors = CheckboxDefaults.colors(checkedColor = AuthTeal)
                )
                Text(
                    "I agree to the Terms and Privacy Policy",
                    fontSize = 12.sp,
                    color = AuthDark
                )
            }

            Spacer(Modifier.height(10.dp))
            AuthPrimaryButton("Create account", onCreateAccount)
            Spacer(Modifier.height(8.dp))
            AuthMessage(message)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                "Already have an account? ",
                color = AuthMuted,
                fontSize = 13.sp
            )
            AuthLink("Sign in", onSignIn)
        }
    }
}

@Composable
private fun ForgotPasswordScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    message: String,
    onBack: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp)
    ) {
        Text(
            "‹",
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(bottom = 24.dp),
            fontSize = 36.sp,
            color = AuthTeal
        )

        AuthLogo()
        Spacer(Modifier.height(24.dp))

        AuthHeading(
            "Forgot password?",
            "Enter your email address to reset your password."
        )

        Spacer(Modifier.height(28.dp))
        AuthLabel("Email")
        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "you@example.com",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(20.dp))
        AuthPrimaryButton("Send reset link", onReset)
        Spacer(Modifier.height(12.dp))
        AuthMessage(message)
    }
}
