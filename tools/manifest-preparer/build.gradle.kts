plugins {
    id("java")
}

dependencies {
    implementation(project(":launcher-model"))
    implementation(project(":launcher-common"))

    implementation(platform("com.fasterxml.jackson:jackson-bom:2.23.0"))
    implementation("com.fasterxml.jackson.core:jackson-databind")

    testImplementation(project(":launcher-http-test-support"))
}
