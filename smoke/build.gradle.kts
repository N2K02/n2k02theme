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
dependencies {
    implementation("dev.n2k02:theme:" + providers.gradleProperty("themeVersion").get())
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
        check(theme == listOf(providers.gradleProperty("themeVersion").get())) { "Unexpected theme package: $theme" }
        val material = graph.allComponents.mapNotNull { it.moduleVersion }
            .filter { it.group == "androidx.compose.material3" && it.name in setOf("material3", "material3-android") }
            .map { it.version }.distinct()
        check(material == listOf("1.6.0-alpha03")) { "Unexpected Material3 ABI: $material" }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyStagedTheme) }
