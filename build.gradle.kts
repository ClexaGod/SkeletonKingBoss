plugins {
    id("java-library")
    id("org.allaymc.gradle.plugin") version "0.2.1"
}

group = "SkeletonKing.ClexaGod.skeletonking"
description = "Skeleton King boss for Allay"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allay {
    api = "0.23.0-SNAPSHOT"
    apiOnly = false

    plugin {
        entrance = "SkeletonKing.ClexaGod.skeletonking.SkeletonKing"
        authors += "ClexaGod"
    }
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.34")
    annotationProcessor("org.projectlombok:lombok:1.18.34")
}
