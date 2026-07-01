// Use cases orchestrate the domain ports. Still framework-free — the only
// dependency beyond `domain` is the SLF4J logging facade.
dependencies {
    implementation(project(":domain"))
    implementation("org.slf4j:slf4j-api")
}
