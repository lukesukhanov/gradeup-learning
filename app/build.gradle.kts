plugins {
    id("ru.lukesv.shared.service")
}

dependencies {
    implementation(libs.shared.oauth.resource.server.starter)
    implementation(libs.shared.postgres.starter)
}
