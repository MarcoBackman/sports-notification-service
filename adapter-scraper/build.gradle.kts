plugins {
    // Makes @Component classes `open` so Spring can manage/proxy them.
    kotlin("plugin.spring")
}

dependencies {
    implementation(project(":domain"))
    implementation("org.springframework:spring-context")
    implementation("org.slf4j:slf4j-api")
    implementation("org.jsoup:jsoup:1.17.2") // not managed by the Spring BOM
}
