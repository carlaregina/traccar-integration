// application: Use cases, depende apenas de domain
plugins {
    java
}

dependencies {
    implementation(project(":domain"))

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testImplementation("org.mockito:mockito-core:5.8.0")
}
