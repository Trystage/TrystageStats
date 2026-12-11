pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
    }
}

rootProject.name = "TrystageStats"

include("core")

/**
 * 平台模块默认只带 forge-1.20.1（参考实现），其余按需打开，避免一次同步把 8 套加载器依赖全拉下来：
 *   ./gradlew -Ptrystage.modules=forge-1.21.11,fabric-1.20.1 build
 *
 * 1.7.10 / 1.8.9 用 ForgeGradle 1.2，与构建所用的 Gradle 版本不兼容，走独立构建，见 docs/BUILD.md。
 */
val modernPlatforms = listOf(
    "forge-1.20.1",
    "forge-1.21.11",
    "fabric-1.20.1",
    "fabric-1.21.11"
)

/**
 * 两处例外：
 *  - 26.3 的 Minecraft 类文件是 Java 25 字节码，Gradle 必须跑在 JDK 25 上，即 Gradle 9.x；
 *    而 ForgeGradle 6 明确拒绝 Gradle 9（"Versions Gradle 9.0 and newer are not supported yet"），
 *    所以 fabric-26.3 是独立构建（自带 Gradle 9.3.0 wrapper + JDK 25），forge-26.3 只能等
 *    ForgeGradle 支持 Gradle 9 之后才能编。
 */

val enabled = (providers.gradleProperty("trystage.modules").orNull ?: modernPlatforms.joinToString(","))
    .split(',')
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .toSet()

modernPlatforms.filter { it in enabled }.forEach { name ->
    include(name)
    project(":$name").projectDir = file("platforms/$name")
}
