plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(8)
    options.compilerArgs.add("-Xlint:-options")
}

// core 的测试是自带 main 的冒烟类（不引 JUnit），默认 test 任务扫不到用例，直接关掉。
tasks.named<Test>("test") {
    enabled = false
}

/**
 * core 不依赖 MC，所以能在没有客户端、没有网络的情况下跑完：
 *   ./gradlew :core:check        # 编译 + 冒烟测试
 *   ./gradlew :core:runLive -Pplayer=Trystage4C01 -Pkey=xxx   # 打真接口的联调（可选）
 */
val smokeTests = mapOf(
    "runCoreSmoke" to "cn.trystage.stats.core.CoreSmokeTest",
    "runOverlaySmoke" to "cn.trystage.stats.core.ui.OverlaySmokeTest",
    "runPresenceSmoke" to "cn.trystage.stats.core.ui.PresenceSmokeTest",
    "runWhoSmoke" to "cn.trystage.stats.core.WhoParserSmokeTest"
)

val smokeTasks = smokeTests.map { (taskName, mainClassName) ->
    tasks.register<JavaExec>(taskName) {
        group = "verification"
        description = "离线冒烟测试：$mainClassName"
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set(mainClassName)
        jvmArgs("-Dfile.encoding=UTF-8")
    }
}

tasks.register("verifyCore") {
    group = "verification"
    description = "跑 core 的全部离线测试（不需要 MC 客户端）"
    dependsOn(smokeTasks)
}

tasks.register<JavaExec>("runLive") {
    group = "verification"
    description = "打真实接口打印一个人的 HUD 数据，需要 -Pplayer 和 -Pkey"
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("cn.trystage.stats.core.ui.LiveOverlay")
    args(providers.gradleProperty("player").getOrElse("Trystage4C01"))
    jvmArgs("-Dfile.encoding=UTF-8")
    providers.gradleProperty("key").orNull?.let { systemProperty("tvst.key", it) }
}

tasks.named("check") {
    dependsOn("verifyCore")
}
