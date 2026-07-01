plugins {
    kotlin("plugin.spring")
    id("org.springframework.boot")
}

// The composition root: the only module that knows about every other module.
dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":adapter-scraper"))
    implementation(project(":adapter-notifier"))
    implementation(project(":adapter-persistence"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
