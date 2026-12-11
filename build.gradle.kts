plugins {
    base
}

allprojects {
    group = "cn.trystage"
    version = providers.gradleProperty("mod_version").getOrElse("0.1.0")
}

subprojects {
    repositories {
        mavenCentral()
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.parchmentmc.org")
    }
}
