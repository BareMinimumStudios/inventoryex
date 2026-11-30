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

repositories {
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
        name = "Inventory EX"
        description = "Server-side inventory and Ender Chest viewer."
        license = "BML-1.1"
        icon = "assets/invex/icon.png"
        author("naomieow")
        author("pokesmells")
        url = "https://github.com/BareMinimumStudios/invex"
        dependencies {
            dependency { modId = "minecraft"; version { start = "26.3"; end = "26.3.1"; endExclusive = true } }
        }
    }
    common { mixins.from("src/invex.modern.mixins.json") }
    fabric("fabric:26.3") {
        minecraftVersion = "26.3"
        loaderVersion = "0.19.5"
        includedClient()
        runs { server() }
        dependencies {
            fabricApi("0.167.0")
            modImplementation("net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21")
            modImplementation("eu.pb4:sgui:2.2.1+26.3")
            include("eu.pb4:sgui:2.2.1+26.3")
            modImplementation("me.lucko:fabric-permissions-api:0.7.0")
            include("me.lucko:fabric-permissions-api:0.7.0")
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version("25") }
                dependency { modId = "fabric-api"; version("0.167.0+26.3") }
                dependency { modId = "fabric-language-kotlin"; version("1.14.2+kotlin.2.4.21") }
            }
            entrypoint("main") {
                adapter.set("kotlin")
                value.set("xyz.naomieow.invex.ModernFabric")
            }
        }
    }
    neoforge("neoforge:26.3") {
        minecraftVersion = "26.3"
        loaderVersion = "26.3.0.115"
        runs { server() }
        dependencies { modImplementation("thedarkcolour:kotlinforforge-neoforge:6.5.0") }
        metadata {
            withToml {
                val toml = asString()
                val index = toml.indexOf("logoFile =")
                check(index >= 0)
                toml.replace(index, index + "logoFile".length, "iconFile")
            }
            modLoader = "kotlinforforge"
            loaderVersion { start = "6.5.0" }
            dependencies {
                dependency { modId = "neoforge"; version("26.3.0.115") }
                dependency { modId = "kotlinforforge"; version("6.5.0") }
            }
        }
    }
}

kotlin {
    jvmToolchain(25)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    for (loader in listOf("fabric", "neoforge")) {
        sourceSets.named("${loader}263") { kotlin.srcDirs("src/common/kotlin", "src/$loader/kotlin") }
    }
    @OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
    compilerVersion.set("2.4.10")
    coreLibrariesVersion = "2.4.10"
}

for (target in listOf("fabric263", "neoforge263")) {
    sourceSets.named(target) { java.srcDir("src/common/java") }
}
sourceSets.named("main") { resources.srcDir("../src/main/resources") }
tasks.withType<Jar>().matching { it.name in setOf("fabric263Jar", "neoforge263Jar") }.configureEach {
    from("../LICENSE")
}
tasks.named("generateFabric263ModJson") {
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
    doFirst { workingDir.mkdirs() }
}