plugins {
    kotlin("jvm") version "2.1.21"
}

kotlin {
    jvmToolchain(17)
}

sourceSets {
    main {
        kotlin.srcDir("../../app/src/main/java/io/github/tmrtmr/qnet/core")
    }
}

dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.1.21")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.4")
}

tasks.test {
    useJUnitPlatform()
}
