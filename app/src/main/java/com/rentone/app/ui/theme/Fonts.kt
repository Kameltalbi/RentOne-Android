package com.rentone.app.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.rentone.app.R

private val interFontName = GoogleFont("Inter")

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val InterFontFamily: FontFamily = FontFamily(
    Font(googleFont = interFontName, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = interFontName, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = interFontName, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = interFontName, fontProvider = fontProvider, weight = FontWeight.Bold),
)
