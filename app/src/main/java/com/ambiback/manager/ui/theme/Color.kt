package com.ambiback.manager.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * The same colors as the AmbiBack web UI (ambiback-ui, src/styles.css), so the native screens
 * and the embedded "Full control" page look like one app: calm neutral surfaces, one blue
 * accent. The colors of the product are the LEDs, not the app.
 * Contrast (WCAG) is noted where a color carries text; all pairs are at least 4.5:1.
 */

// ---- Light ----
val BgLight = Color(0xFFF3F4F6)
val CardLight = Color(0xFFFFFFFF)
val FillLight = Color(0xFFECEEF2)
val LineLight = Color(0xFFDFE2E8)
val TextLight = Color(0xFF16181D)          // 16.1:1 on Bg, 17.8:1 on Card
val Text2Light = Color(0xFF565D6B)         // 6.0:1 on Bg, 6.6:1 on Card, 5.7:1 on Fill
val AccentLight = Color(0xFF2457C5)        // 5.9:1 on Bg, 6.5:1 on Card; white on it 6.5:1
val OnAccentLight = Color(0xFFFFFFFF)
val AccentContainerLight = Color(0xFFDCE6FB)
val OnAccentContainerLight = Color(0xFF0F2A66)   // 10.9:1
// Selected chips and the unfilled part of sliders: a quiet tint of the accent.
val TintLight = Color(0xFFDCE4F5)          // Text 13.9:1, Accent 5.1:1 on it
val NeutralLight = Color(0xFF4A5A7A)
val OutlineLight = Color(0xFF757C8A)       // 4.2:1 on Card, 3.8:1 on Bg (control borders need 3:1)
val ErrorLight = Color(0xFFB3261E)         // 6.5:1 on Card
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFF9DEDC)
val OnErrorContainerLight = Color(0xFF601410)    // 10.3:1
val WarnLight = Color(0xFF9A6700)          // 4.9:1 on Card
val WarnContainerLight = Color(0xFFFBEFD0)
val OnWarnContainerLight = Color(0xFF3D2A00)     // 12.0:1
val OkLight = Color(0xFF1E7B3A)            // 5.3:1 on Card

// ---- Dark ----
val BgDark = Color(0xFF0E1014)
val CardDark = Color(0xFF181B22)
val CardHighDark = Color(0xFF1E222B)       // dialogs and menus, one step above the cards
val FillDark = Color(0xFF232733)
val LineDark = Color(0xFF2A2F3A)
val TextDark = Color(0xFFECEEF2)           // 16.4:1 on Bg, 14.8:1 on Card
val Text2Dark = Color(0xFFA3AABA)          // 8.2:1 on Bg, 7.4:1 on Card, 6.4:1 on Fill
val AccentDark = Color(0xFF8AB0FF)         // 8.8:1 on Bg, 8.0:1 on Card
val OnAccentDark = Color(0xFF0E1014)       // 8.8:1
val AccentContainerDark = Color(0xFF22386B)
val OnAccentContainerDark = Color(0xFFDCE6FF)    // 9.1:1
val TintDark = Color(0xFF26334F)           // Text 10.8:1, Accent 5.8:1 on it
val NeutralDark = Color(0xFFB4C2DE)
val OutlineDark = Color(0xFF7C8496)        // 4.6:1 on Card, 5.1:1 on Bg
val ErrorDark = Color(0xFFFF9A92)          // 8.4:1 on Card
val OnErrorDark = Color(0xFF4A0D09)
val ErrorContainerDark = Color(0xFF5C1D18)
val OnErrorContainerDark = Color(0xFFFFDAD6)     // 9.9:1
val WarnDark = Color(0xFFF2C14E)           // 10.3:1 on Card
val WarnContainerDark = Color(0xFF4A3A0C)
val OnWarnContainerDark = Color(0xFFFFE7A8)      // 9.1:1
val OkDark = Color(0xFF6FD08C)             // 9.1:1 on Card
