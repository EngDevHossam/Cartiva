package com.rmztech.commerce.testing

object Fixtures {
    fun page(id: Int, total: Int, offset: Int) = """
        {"total":$total,"skip":$offset,"limit":1,"products":[
        {"id":$id,"title":"Watch $id","category":"Tech","price":10.05,
        "stock":3,"thumbnail":"","description":"Wristwatch","rating":4.5}]}
    """.trimIndent()
}
