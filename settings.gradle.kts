pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "Commerce"
include(":app", ":domain", ":data", ":presentation", ":core:network",
    ":core:database",
    ":core:designsystem",
    ":core:common",
    ":core:testing",
    ":feature:home",
    ":feature:search",
    ":feature:details",
    ":feature:wishlist",
    ":feature:cart",
    ":feature:delivery",
    ":feature:review",
    ":feature:confirmation")
if (providers.gradleProperty("enableBenchmark").orNull == "true") include(":benchmark")

include(":feature:auth", ":feature:onboarding", ":feature:categories", ":feature:profile", ":feature:settings", ":feature:orders", ":feature:notifications", ":feature:payment", ":core:security", ":core:datastore")

include(":core:model", ":core:navigation", ":core:analytics")
