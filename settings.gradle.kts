pluginManagement {
    val nexus: String? by settings

    repositories {
        nexus?.also { maven(it) }
        mavenLocal()
    }
}

dependencyResolutionManagement {
    val nexus: String? by settings

    repositories {
        repositoriesMode = RepositoriesMode.PREFER_SETTINGS
        nexus?.also { maven(it) }
        mavenLocal()
    }
}

rootProject.name = "gradle-problem"


