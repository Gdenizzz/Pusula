package com.pusula.app

/** Original local illustrations; an uploaded product photo takes precedence. */
internal fun productIllustration(id: String?): Int? = when (id) {
    "tent" -> R.drawable.product_tent
    "bag" -> R.drawable.product_bag
    "mat" -> R.drawable.product_mat
    "stove" -> R.drawable.product_stove
    "cup" -> R.drawable.product_cup
    "bottle" -> R.drawable.product_bottle
    "lamp" -> R.drawable.product_lamp
    "pack" -> R.drawable.product_pack
    "chair" -> R.drawable.product_chair
    "compass" -> R.drawable.product_compass
    "headlamp" -> R.drawable.product_headlamp
    "table" -> R.drawable.product_table
    "poles" -> R.drawable.product_poles
    "raincoat" -> R.drawable.product_raincoat
    "firstaid" -> R.drawable.product_firstaid
    "cookset" -> R.drawable.product_cookset
    "cutlery" -> R.drawable.product_cutlery
    "cooler" -> R.drawable.product_cooler
    "pillow" -> R.drawable.product_pillow
    "tarp" -> R.drawable.product_tarp
    else -> null
}
