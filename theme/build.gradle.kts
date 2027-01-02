import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("maven-publish")
}
android {
    namespace = "dev.n2k02.theme"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    publishing { singleVariant("release") { withSourcesJar() } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3:1.6.0-alpha03")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(platform("androidx.compose:compose-bom:2026.12.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                groupId = "dev.n2k02"
                artifactId = "theme"
                version = providers.gradleProperty("themeVersion").orElse("0.1.0-SNAPSHOT").get()
                from(components["release"])
            }
        }
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/N2K02/n2k02theme")
                credentials {
                    username = providers.environmentVariable("GITHUB_ACTOR").orNull
                    password = providers.environmentVariable("GITHUB_TOKEN").orNull
                }
            }
        }
    }
}

// Expressive APIs are binary-sensitive. Verify both library variants without forcing
// downstream consumers to our pin; the host APK must verify its own resolved graph.
val verifyComposeMaterial3RuntimeAbi = tasks.register("verifyComposeMaterial3RuntimeAbi") {
    group = "verification"
    description = "Verify the tested Material3 ABI in compile and runtime classpaths."
    doLast {
        val expected = "1.6.0-alpha03"
        listOf("debugCompileClasspath", "debugRuntimeClasspath",
            "releaseCompileClasspath", "releaseRuntimeClasspath").forEach { name ->
            val selected = configurations.getByName(name).incoming.resolutionResult.allComponents
                .mapNotNull { it.moduleVersion }
                .filter { it.group == "androidx.compose.material3" &&
                    it.name in setOf("material3", "material3-android") }
                .map { it.version }.distinct()
            check(selected == listOf(expected)) {
                "$name selected Material3 $selected; expected $expected. Update the pin and ABI checks together."
            }
        }
    }
}
tasks.matching { it.name == "preBuild" || it.name == "check" }.configureEach {
    dependsOn(verifyComposeMaterial3RuntimeAbi)
}


// Immutable exact experimental Maven bytes must reproduce before publication.
tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
