plugins {
    kotlin("plugin.spring") // open classes for @Transactional/@Repository proxies
    kotlin("plugin.jpa")    // no-arg constructor for @Entity classes
}

dependencies {
    implementation(project(":domain"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
}
