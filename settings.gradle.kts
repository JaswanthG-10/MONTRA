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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Montra"

include(":app")
include(":core:designsystem")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":core:notifications")
include(":core:billing")

include(":feature:today")
include(":feature:habits")
include(":feature:journeys")
include(":feature:focus")
include(":feature:tasks")
include(":feature:stats")
include(":feature:mantras")
include(":feature:settings")
