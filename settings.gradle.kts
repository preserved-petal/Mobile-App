pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    // Google-hosted Maven Central mirror for Robolectric's large native runtime.
    // Keep the existing repositories for all other dependency groups.
    maven {
      name = "RobolectricCentralMirror"
      url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
      content { includeGroup("org.robolectric") }
    }
    mavenCentral()
  }
}

rootProject.name = "FormatiQs"

include(":app")
