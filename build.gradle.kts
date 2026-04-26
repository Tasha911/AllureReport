plugins {
    id("java")
    id("io.qameta.allure") version "4.0.1"
}

group = "org.home"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val allureVersion = "2.34.0"

allure {
    version = allureVersion
    adapter {
        autoconfigure = true
        frameworks {
            junit5 {
                adapterVersion = allureVersion
            }
        }
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    testImplementation("com.codeborne:selenide:7.16.0")
    testImplementation("io.qameta.allure:allure-selenide:$allureVersion")

    testImplementation("com.github.javafaker:javafaker:1.0.2")
    testImplementation("org.slf4j:slf4j-simple:2.0.3")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testCompileOnly("org.projectlombok:lombok:1.18.36")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.36")
}

tasks.test {
    useJUnitPlatform()

    systemProperty("selenide.headless", System.getProperty("selenide.headless"))
    systemProperty(
        "chromeoptions.prefs",
        System.getProperty("chromeoptions.prefs", "profile.password_manager_leak_detection=false")
    )
}
