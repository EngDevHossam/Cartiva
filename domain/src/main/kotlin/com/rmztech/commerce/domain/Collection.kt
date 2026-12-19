package com.rmztech.commerce.domain

private fun featured(id: Int, title: String, price: Long, category: String, copy: String) =
    Product(-id, title, category, price * 100, 12, "", copy, 4.8,
        listOf("Beautiful finish and exactly as pictured.", "Great quality for the price."))

private fun headphones(id: Int, color: String, price: Long) =
    featured(id, "$color Headphones", price, "Tech",
        "Wireless over-ear headphones with rich, balanced sound, soft cushions and up to 40 hours of battery life.")

val collection = listOf(
    headphones(1, "Sage", 129),
    featured(5, "Everyday Tote", 39, "Style", "A roomy cotton canvas tote with reinforced handles and an inside pocket."),
    featured(6, "Amber Perfume", 89, "Style", "Warm amber, cedar and vanilla. Eau de parfum, 50 ml."),
    headphones(2, "Onyx", 149), headphones(3, "Ivory", 129), headphones(4, "Terracotta", 119)
)

fun Product.arabicTitle(): String = when (id) {
    -1 -> "سماعات أخضر مريمي"
    -2 -> "سماعات أسود فحمي"
    -3 -> "سماعات عاجي"
    -4 -> "سماعات برتقالي"
    -5 -> "حقيبة قماش يومية"
    -6 -> "عطر العنبر"
    else -> title
}

fun Product.arabicDescription(): String = when (id) {
    in -4..-1 -> "سماعات لاسلكية بصوت متوازن ووسائد ناعمة وبطارية تدوم حتى ٤٠ ساعة."
    -5 -> "حقيبة قطنية واسعة بمقابض مقوّاة وجيب داخلي."
    -6 -> "مزيج دافئ من العنبر وخشب الأرز والفانيليا. ٥٠ مل."
    else -> description
}
