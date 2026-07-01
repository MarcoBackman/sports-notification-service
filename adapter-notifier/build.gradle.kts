plugins {
    kotlin("plugin.spring")
}

dependencies {
    implementation(project(":domain"))
    implementation("org.springframework:spring-web")      // RestClient
    implementation("org.springframework:spring-context")  // @Component
    implementation("org.springframework.boot:spring-boot") // @ConfigurationProperties
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin") // JSON bodies
    implementation("org.slf4j:slf4j-api")
}
