import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.mavenPublish)
}

val groupName = "io.github.radwanalmsora"
val artifactName = "validation-dsl"
val libVersion = providers.gradleProperty("VERSION_NAME").get()

group = groupName
version = libVersion

kotlin {
    explicitApi()

    // The JVM artifact is used by Android and Desktop apps (Java 11 bytecode works on both).
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    js(IR) { nodejs() }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(groupName, artifactName, libVersion)

    pom {
        name.set("Validation DSL")
        description.set(
            "Kotlin Multiplatform form validation DSL with ready-made Arabic and English error messages.",
        )
        inceptionYear.set("2026")
        url.set("https://github.com/radwanalmsora/validation-dsl")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("radwanalmsora")
                name.set("Radwan Almsora")
                url.set("https://github.com/radwanalmsora")
            }
        }
        scm {
            url.set("https://github.com/radwanalmsora/validation-dsl")
            connection.set("scm:git:git://github.com/radwanalmsora/validation-dsl.git")
            developerConnection.set("scm:git:ssh://git@github.com/radwanalmsora/validation-dsl.git")
        }
    }
}
