pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
val themeSmoke = providers.gradleProperty("themeSmoke").orNull == "true"
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (themeSmoke) mavenLocal { content { includeModule("dev.n2k02", "theme") } }
        google()
        mavenCentral()
    }
}
rootProject.name = "n2k02theme"
include(":theme")
if (themeSmoke) include(":smoke")
