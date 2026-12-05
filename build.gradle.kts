import java.util.jar.JarFile

// Needed for the tests (because of Vault)
configurations.all {
    resolutionStrategy.capabilitiesResolution.withCapability("org.bukkit:bukkit") {
        select("io.papermc.paper:paper-api:26.3.build.+")
    }
}

fun getMockBukkitPaperVersion(mockBukkitNotation: String): String {
    // 1. Create a temporary, isolated configuration to resolve just this one dependency
    val tempDep = dependencies.create(mockBukkitNotation)
    val detachedConfig = configurations.detachedConfiguration(tempDep).apply {
        isTransitive = false // Only download the MockBukkit JAR itself, making it much faster
    }

    val mockbukkitJar = detachedConfig.resolve()
        .find { it.name.startsWith("mockbukkit-") }

    if (mockbukkitJar != null) {
        JarFile(mockbukkitJar).use { jarFile ->
            val paperVersion = jarFile.manifest?.mainAttributes?.getValue("Paper-Version")
            return paperVersion ?: "1.21-R0.1-SNAPSHOT"
        }
    }
    return "1.21-R0.1-SNAPSHOT"
}

plugins {
    id("java-library")
    id("xyz.jpenilla.run-paper") version "3.1.0"
    kotlin("jvm") version "2.4.21"
    id("com.google.devtools.ksp") version "2.3.10"
    id("com.gradleup.shadow") version "9.6.1"
    `maven-publish`
}

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.essentialsx.net/releases/") // EssentialsX
    maven("https://repo.glaremasters.me/repository/towny/") // Towny
    maven("https://jitpack.io") // Vault
    maven("https://repo.mikeprimm.com/") // Dynmap
}

val runPlugins = configurations.create("runPlugins") { isTransitive = false }
val mockBukkit = "org.mockbukkit.mockbukkit:mockbukkit-v26.3:4.130.1"
val paperVersion = getMockBukkitPaperVersion(mockBukkit)

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    compileOnly("org.chromagaming:Chroma-Core:2.0-SNAPSHOT")
    runPlugins("org.chromagaming:Chroma-Core:2.0-SNAPSHOT")
    compileOnly("net.essentialsx:EssentialsX:2.21.2")
    compileOnly("com.palmergames.bukkit.towny:towny:0.103.2.0")
    compileOnly("com.github.TownyAdvanced:Dynmap-Towny:1.3.2")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7")
    compileOnly("us.dynmap:dynmap-api:2.5")
    ksp("org.chromagaming:ButtonProcessor:2.0-SNAPSHOT")

    testImplementation(kotlin("test-junit5"))
    testImplementation(mockBukkit)
    testImplementation("io.papermc.paper:paper-api:$paperVersion")
    testImplementation("org.chromagaming:Chroma-Core:2.0-SNAPSHOT")
    testImplementation("com.github.MilkBowl:VaultAPI:1.7")
    testImplementation("org.junit.platform:junit-platform-runner:1.14.5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    shadowJar {
        archiveClassifier.set("")
    }

    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion("26.3")
        jvmArgs("-Xms2G", "-Xmx2G")

        downloadPlugins {
            github("MilkBowl", "Vault", "1.7.3", "Vault.jar")
            github("EssentialsX", "Essentials", "2.22.0", "EssentialsX-2.22.0.jar")
        }

        pluginJars.from(runPlugins)
    }

    processResources {
        val props = mapOf("version" to version.toString().replace("-SNAPSHOT", ""))
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    test {
        useJUnit()
    }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

kotlin {
    jvmToolchain(25)
}
