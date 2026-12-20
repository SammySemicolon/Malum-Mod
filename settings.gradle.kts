pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.parchmentmc.org")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.neoforged.net/releases")
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.spongepowered.mixin") {
                useModule("org.spongepowered:mixingradle:0.7-SNAPSHOT")
            }
        }
    }
}

rootProject.name = "Malum"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.5.0"
}

if (file("Lodestone").exists()) {
    includeBuild("Lodestone") {
        dependencySubstitution {
            substitute(module("team.lodestar.lodestone:lodestone")).using(project(":"))
        }
    }
}
if (file("WaywardAttributes").exists()) {
    includeBuild("WaywardAttributes") {
        dependencySubstitution {
            substitute(module("team.lodestar.wayward_attributes:wayward_attributes")).using(project(":"))
        }
    }
}