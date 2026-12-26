import groovy.json.JsonSlurper
import groovy.json.JsonOutput
import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    kotlin("jvm") version "2.4.10"
    id("earth.terrarium.cloche") version "0.19.13"
}

group = "xyz.naomieow.invex"
version = Regex("(?m)^version = \"([^\"]+)\"").find(file("../build.gradle.kts").readText())!!.groupValues[1]

val mc = providers.gradleProperty("minecraftTarget").getOrElse("26.3")
require(mc in setOf("26.3", "26.4", "26.4.1"))
val equipment = mc != "26.3"
val testEquipment = providers.gradleProperty("withEquipment").isPresent
val suffix = mc.replace(".", "")
val apiVersion = if (mc == "26.4.1") "0.170.1" else if (equipment) "0.169.4" else "0.167.0"
val neo = if (mc == "26.4.1") "26.4.1.5-beta" else if (equipment) "26.4.0.34-beta" else "26.3.0.115"
val kff = if (equipment) "6.6.0" else "6.5.0"
val sgui = if (equipment) "2.3.0+26.4" else "2.2.1+26.3"

repositories {
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    mavenCentral()
    cloche {
        librariesMinecraft()
        main()
        mavenFabric()
        mavenNeoforgedMeta()
        mavenNeoforged()
    }
    maven("https://maven.nucleoid.xyz")
    maven("https://thedarkcolour.github.io/KotlinForForge/")
}

cloche {
    metadata {
        modId = "invex"
        name = "InventoryEX"
        description = "Server-side inventory and Ender Chest viewer."
        license = "BML-1.1"
        icon = "assets/invex/icon.png"
        author("naomieow")
        author("pokesmells")
        url = "https://github.com/BareMinimumStudios/inventoryex"
        dependencies {
            dependency { modId = "minecraft"; version { start = mc; end = if (mc == "26.4.1") "26.4.2" else "$mc.1"; endExclusive = true } }
        }
    }
    common { mixins.from("src/invex.modern.mixins.json") }
    fabric("fabric:$mc") {
        minecraftVersion = mc
        loaderVersion = if (equipment) "0.20.1" else "0.19.5"
        includedClient()
        runs { server() }
        dependencies {
            fabricApi(apiVersion)
            if (equipment) modCompileOnly("maven.modrinth:trinkets-updated:vL6jFN3i")
            modImplementation("net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21")
            modImplementation("eu.pb4:sgui:$sgui")
            include("eu.pb4:sgui:$sgui")
            if (!equipment) {
                modImplementation("me.lucko:fabric-permissions-api:0.7.0")
                include("me.lucko:fabric-permissions-api:0.7.0")
            }
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version("25") }
                dependency { modId = "fabric-api"; version("$apiVersion+$mc") }
                dependency { modId = "fabric-language-kotlin"; version("1.14.2+kotlin.2.4.21") }
            }
            entrypoint("main") {
                adapter.set("kotlin")
                value.set("xyz.naomieow.invex.ModernFabric")
            }
        }
    }
    neoforge("neoforge:$mc") {
        minecraftVersion = mc
        loaderVersion = neo
        runs { server() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge-neoforge:$kff")
            if (equipment) {
                val integration = "maven.modrinth:curios:kSx3HRFK"
                if (testEquipment) modImplementation(integration) else modCompileOnly(integration)
            }
        }
        metadata {
            withToml {
                val toml = asString()
                val index = toml.indexOf("logoFile =")
                check(index >= 0)
                toml.replace(index, index + "logoFile".length, "iconFile")
            }
            modLoader = "kotlinforforge"
            loaderVersion { start = kff }
            dependencies {
                dependency { modId = "neoforge"; version(neo) }
                dependency { modId = "kotlinforforge"; version(kff) }
            }
        }
    }
}

kotlin {
    jvmToolchain(25)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    for (loader in listOf("fabric", "neoforge")) {
        val branch = if (equipment) "26.4" else "26.3"
        sourceSets.named("$loader$suffix") {
            kotlin.srcDirs("../src/main/kotlin/xyz/naomieow/invex/shared", "src/common/kotlin",
                "src/$loader/kotlin", "src/$branch/common/kotlin", "src/$branch/$loader/kotlin")
        }
    }
    @OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
    compilerVersion.set("2.4.10")
    coreLibrariesVersion = "2.4.10"
}

for (target in listOf("fabric${suffix}", "neoforge${suffix}")) {
    sourceSets.named(target) { java.srcDir("src/common/java") }
}
sourceSets.named("main") { resources.srcDir("../src/main/resources") }
tasks.withType<Jar>().matching { it.name in setOf("fabric${suffix}Jar", "neoforge${suffix}Jar") }.configureEach {
    from("../LICENSE")
}
tasks.named("generateFabric${suffix}ModJson") {
    doLast {
        outputs.files.asFileTree.matching { include("**/fabric.mod.json") }.forEach {
            @Suppress("UNCHECKED_CAST")
            val metadata = JsonSlurper().parse(it) as MutableMap<String, Any>
            metadata["environment"] = "server"
            it.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(metadata)))
        }
    }
}

tasks.withType<JavaExec>().matching { it.name.startsWith("run") }.configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(25)) })
    workingDir = layout.buildDirectory.dir("run/$name").get().asFile
    standardInput = System.`in`
    if (name.endsWith("Server")) args("nogui")
    doFirst { workingDir.mkdirs() }
}
