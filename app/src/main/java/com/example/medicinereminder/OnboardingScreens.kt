
package com.example.medicinereminder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DoseTeal = Color(0xFF105E68)
private val DoseCream = Color(0xFFF5F3EE)
private val DoseMint = Color(0xFFDDEFEA)
private val DoseOrange = Color(0xFFE88928)
private val DoseInk = Color(0xFF202D2B)
private val DoseMuted = Color(0xFF777D79)

@Composable
fun PillLogo(modifier: Modifier = Modifier, size: Int = 50) {
    Box(
        modifier = modifier
            .size((size * 1.8f).dp)
            .clip(RoundedCornerShape((size * 0.42f).dp))
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .rotate(-45f)
                .size((size * 0.98f).dp, (size * 0.54f).dp)
                .clip(RoundedCornerShape(50))
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(DoseTeal)
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(DoseOrange)
            )
        }
    }
}

@Composable
fun OnboardingScreens(onFinished: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }

    if (page == 0) {
        // PAGE 1: Splash screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DoseTeal)
                .clickable { page = 1 }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PillLogo(size = 54)

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Dosewell",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Never miss a dose",
                    color = Color(0xFFD5E6E7),
                    fontSize = 14.sp
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PageDots(activePage = 0)

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Tap to continue",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        // PAGE 2: Onboarding introduction
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DoseCream)
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PillLogo(size = 16)

                Text(
                    text = "Skip",
                    modifier = Modifier.clickable { onFinished() },
                    color = DoseInk,
                    fontSize = 13.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }

            Spacer(Modifier.height(20.dp))

            // Illustration panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DoseMint),
                contentAlignment = Alignment.Center
            ) {
                ClockIllustration()
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Never miss a dose",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = DoseInk
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Set your medicines once and get a gentle reminder at exactly the right time, every day.",
                fontSize = 13.sp,
                lineHeight = 21.sp,
                color = DoseMuted
            )

            Spacer(Modifier.weight(1f))

            PageDots(activePage = 1)

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onFinished,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoseTeal
                )
            ) {
                Text(
                    text = "Next",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PageDots(activePage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .then(
                        if (index == activePage) {
                            Modifier
                                .width(18.dp)
                                .height(6.dp)
                        } else {
                            Modifier.size(6.dp)
                        }
                    )
                    .clip(CircleShape)
                    .background(
                        if (index == activePage) DoseTeal
                        else Color(0xFFC8CECA)
                    )
            )
        }
    }
}

@Composable
private fun ClockIllustration() {
    Box(
        modifier = Modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = size.minDimension * 0.82f
            val left = (size.width - diameter) / 2
            val top = (size.height - diameter) / 2

            drawCircle(
                color = DoseTeal,
                radius = diameter / 2,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 4.dp.toPx()
                )
            )

            drawLine(
                color = DoseTeal,
                start = androidx.compose.ui.geometry.Offset(
                    center.x, center.y - diameter * 0.28f
                ),
                end = center,
                strokeWidth = 4.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            drawLine(
                color = DoseTeal,
                start = center,
                end = androidx.compose.ui.geometry.Offset(
                    center.x + diameter * 0.22f,
                    center.y + diameter * 0.12f
                ),
                strokeWidth = 4.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 2.dp, bottom = 18.dp)
                .rotate(-45f)
                .size(34.dp, 19.dp)
                .clip(RoundedCornerShape(50))
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(DoseTeal)
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(DoseOrange)
            )
        }
    }
}
