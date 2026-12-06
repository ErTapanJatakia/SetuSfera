pluginManagement {
    repositories {
        // Resolve Kotlin/Compose plugin markers directly from the Gradle Plugin Portal first.
        maven { url = uri("https://plugins.gradle.org/m2/") }
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SetuSfera"
include(":app")
