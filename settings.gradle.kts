pluginManagement {
    includeBuild("build-logic")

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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "YappAttendance"
include(":app")
include(":domain")
include(":data")
include(":feature:home")
include(":feature:home:attendance")
include(":feature:home:approval")
include(":feature:home:notification")
include(":feature:home:team:verification")
include(":feature:home:team:verifications")
include(":feature:home:team:verification-feed")
include(":feature:board")
include(":feature:community")
include(":feature:community:afterparty")
include(":feature:community:settlement")
include(":feature:community:my-settlement")
include(":feature:community:candidates")
include(":feature:my")
include(":feature:setting")
include(":feature:schedule")
include(":feature:splash")
include(":feature:login")
include(":feature:signup")
include(":core:designsystem")
include(":core:network")
include(":core:datastore")
include(":core:preview")
include(":core:ui")
include(":feature:community:gathering")
include(":feature:community:impromptu")
