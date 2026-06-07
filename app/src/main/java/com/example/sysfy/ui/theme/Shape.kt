package com.example.sysfy.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    // Small elements (e.g., checkboxes, small tags, tooltips)
    small = RoundedCornerShape(8.dp),
    
    // Medium elements (e.g., Answer Option Cards, Dialogs)
    // The options in the screenshot have a distinct but not exaggerated curve.
    medium = RoundedCornerShape(12.dp),
    
    // Large elements (e.g., "Continue" Button, Bottom Sheets)
    // The continue button is fully pill-shaped.
    large = RoundedCornerShape(percent = 50) 
)