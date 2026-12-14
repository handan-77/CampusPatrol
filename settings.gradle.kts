pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // 高德地图 SDK 仓库
        maven { url = uri("https://maven.amap.com/repos/amap/public/") }
    }
}
rootProject.name = "CampusPatrol"
include(":app")
