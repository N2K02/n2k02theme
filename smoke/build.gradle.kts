import java.io.File
import java.security.MessageDigest
import org.gradle.api.artifacts.result.ResolvedDependencyResult

// CI fixture only; never included in a normal library build or publication.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "dev.n2k02.theme.smoke"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "dev.n2k02.theme.smoke"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1"
    }
    buildFeatures { compose = true }
    buildTypes {
        release {
            isMinifyEnabled = true
            signingConfig = signingConfigs.getByName("debug") // disposable synthetic CI fixture only
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
val exactThemeVersion = providers.gradleProperty("themeVersion").get()
// Pin this module alone: a release dependency may otherwise request a higher stable version.
configurations.configureEach { resolutionStrategy.force("dev.n2k02:theme:$exactThemeVersion") }
dependencies {
    implementation("dev.n2k02:theme:$exactThemeVersion") { version { strictly(exactThemeVersion) } }
    implementation("dev.n2k02.fixture:theme-consumer:1")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3:1.6.0-alpha03")
    implementation("androidx.compose.material:material-icons-core")
}
val verifyStagedTheme = tasks.register("verifyStagedTheme") {
    doLast {
        val configuration = configurations.getByName("releaseRuntimeClasspath")
        val graph = configuration.incoming.resolutionResult
        val theme = graph.allComponents.mapNotNull { it.moduleVersion }
            .filter { it.group == "dev.n2k02" && it.name == "theme" }.map { it.version }.distinct()
        check(theme == listOf(exactThemeVersion)) { "Unexpected theme package: $theme" }
        val artifacts = configuration.resolvedConfiguration.resolvedArtifacts
            .filter { it.moduleVersion.id.group == "dev.n2k02" && it.name == "theme" }
        check(artifacts.size == 1) { "Expected one theme AAR, found ${artifacts.size}" }
        val actual = artifacts.single().file
        val staged = file("${System.getProperty("user.home")}/.m2/repository/dev/n2k02/theme/$exactThemeVersion/theme-$exactThemeVersion.aar")
        fun digest(file: File): String = MessageDigest.getInstance("SHA-256")
            .digest(file.readBytes()).joinToString("") { "%02x".format(it) }
        check(actual.extension == "aar" && digest(actual) == digest(staged)) { "Resolved AAR differs from staged bytes" }
        println("Exact resolved theme AAR SHA256: ${digest(actual)}")
        val competing = graph.allDependencies.filterIsInstance<ResolvedDependencyResult>()
            .any { it.requested.displayName == "dev.n2k02:theme:0.1.21" && it.selected.moduleVersion?.version == exactThemeVersion }
        check(competing) { "Higher stable transitive version did not resolve to exact experimental pin" }
        val material = graph.allComponents.mapNotNull { it.moduleVersion }
            .filter { it.group == "androidx.compose.material3" && it.name in setOf("material3", "material3-android") }
            .map { it.version }.distinct()
        check(material == listOf("1.6.0-alpha03")) { "Unexpected Material3 ABI: $material" }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyStagedTheme) }
