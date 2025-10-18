package com.example.db.table

import org.jetbrains.exposed.sql.Table

object CachedKataResponses : Table("CachedKataResponses") {
    val id = char("id", 36).uniqueIndex()
    val kataUrl = varchar("kataUrl", 255)
    val language = varchar("language", 50)
    val endpoint = varchar("endpoint", 50)
    val cachedResponse = text("cachedResponse")  // Use text if JSON column unsupported
    val createdAt = long("createdAt")
    val updatedAt = long("updatedAt")

    override val primaryKey = PrimaryKey(id)

    init {
        uniqueIndex(kataUrl, language, endpoint)
    }
}