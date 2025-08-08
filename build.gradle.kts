plugins {
    id("java")
    id("com.gradleup.shadow") version "8.3.6"
}

group = "io.github.satorugg"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")
    implementation(group = "mysql", name = "mysql-connector-java", version = "8.0.33")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.test {
    useJUnitPlatform()
}

// ShadowJar configuration: bundle implementation deps, relocate mysql to avoid conflicts
tasks {
    // Configure the shadowJar task provided by the plugin
    shadowJar {
        // remove "-all" classifier so the artifact looks like a normal plugin jar
        archiveClassifier.set("")

        // relocate the MySQL connector package to a private package under your group
        relocate("com.mysql", "${group}.libs.com.mysql")

        // merge service files (useful for some libs)
        mergeServiceFiles()

        // optional: minimize() // Uncomment only after thorough testing
    }

    // Make build produce the shadow jar
    build {
        dependsOn(shadowJar)
    }
}