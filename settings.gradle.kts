pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {  // @todo: Gradle 8.5 syntax
        google()
        mavenCentral()
    }
}

rootProject.name = "Odometer"
include(":app")
