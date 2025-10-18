import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)

}

group = "com.example"
version = "0.0.1"

application {
    mainClass.set("com.example.ApplicationKt")
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation("ch.qos.logback:logback-classic:1.5.13")
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.config.yaml)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)

    // Exposed ORM
    implementation("org.jetbrains.exposed:exposed-core:0.43.0")
    implementation("org.jetbrains.exposed:exposed-dao:0.43.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.43.0")

    // MySQL driver
    implementation("com.mysql:mysql-connector-j:8.2.0")


    //
    implementation("com.zaxxer:HikariCP:5.0.1")

    // Auth
    implementation("io.ktor:ktor-server-auth:2.3.4")
    implementation("io.ktor:ktor-server-auth-jwt:2.3.4")
    implementation("com.auth0:java-jwt:4.4.0")

    // Hashing
    implementation("org.mindrot:jbcrypt:0.4")

    // Stripe
    implementation("com.stripe:stripe-java:24.9.0")

    implementation("io.github.cdimascio:dotenv-kotlin:6.4.1")

}


ktor {
    fatJar {
        archiveFileName.set("ktor-app-all.jar")
    }
}
