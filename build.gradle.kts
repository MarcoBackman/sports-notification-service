import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Plugins are declared here (with `apply false`) so their versions live in one
// place; each module opts in to the ones it actually needs.
plugins {
    kotlin("jvm") version "1.9.25" apply false
    kotlin("plugin.spring") version "1.9.25" apply false
    kotlin("plugin.jpa") version "1.9.25" apply false
    id("org.springframework.boot") version "3.3.5" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
}

val springBootVersion = "3.3.5"

allprojects {
    group = "com.marcobackman.sports"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

// Shared configuration applied to every module. Keeps individual module build
// files tiny (they only declare their own dependencies).
subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "io.spring.dependency-management")

    // Align every third-party version through the Spring Boot BOM so modules can
    // list dependencies without repeating versions.
    configure<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension> {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
        }
    }

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        kotlinOptions {
            // `-Xjsr305=strict` makes Spring's nullability annotations enforced by Kotlin.
            freeCompilerArgs = listOf("-Xjsr305=strict")
            jvmTarget = "21"
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    dependencies {
        "testImplementation"("org.jetbrains.kotlin:kotlin-test-junit5")
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }
}
