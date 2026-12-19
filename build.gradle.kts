import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension

plugins {
    id("dev.prism")
}

group = "com.leclowndu93150"
version = "3.1.0"

prism {
    curseMaven()
    maven("Leclown", "https://maven.leclowndu93150.dev/releases")
    maven("Xander", "https://maven.isxander.dev/releases")

    metadata {
        modId = "libertyvillagers"
        name = "Liberty's Villagers"
        description = "Quality of life improvements for villagers, iron golems and village cats."
        license = "MIT"
        author("Leclowndu93150")
        author("gitsh01")
    }
    publishing {
        changelogFile = "CHANGELOG.md"
        type = STABLE
        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "1334457"
        }
        dependencies {
            requires("baguettelib")
            requires("yacl")
        }
    }

    version("1.20.1") {
        parchmentMinecraftVersion = "1.20.1"
        parchmentMappingsVersion = "2023.09.03"

        common {
            compileOnly("io.github.llamalad7:mixinextras-common:0.4.1")
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-1.20.1-common:2.0.7")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-forge")
        }
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.92.9+1.20.1")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-1.20.1-fabric:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-fabric")
            }
        }
        forge {
            loaderVersion = "47.4.10"
            rawProject { gameTests() }
            dependencies {
                compileOnly("io.github.llamalad7:mixinextras-common:0.4.1")
                annotationProcessor("io.github.llamalad7:mixinextras-common:0.4.1")
                jarJar("io.github.llamalad7:mixinextras-forge:0.4.1")
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-1.20.1-forge:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-forge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-forge")
            }
        }
    }

    version("1.21.1") {
        parchmentMinecraftVersion = "1.21.1"
        parchmentMappingsVersion = "2024.11.17"

        common {
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-1.21.1-common:2.0.7")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-neoforge")
        }
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.116.17+1.21.1")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-1.21.1-fabric:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-fabric")
            }
        }
        neoforge {
            loaderVersion = "21.1.252"
            rawProject { gameTests() }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-1.21.1-neoforge:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-neoforge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-neoforge")
            }
        }
    }

    version("26.1.2") {
        common {
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-26.1.2-common:2.0.7")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.1-neoforge")
        }
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.155.3+26.1.2")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.1.2-fabric:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.1-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.1-fabric")
            }
        }
        neoforge {
            loaderVersion = "26.1.2.124"
            rawProject { gameTests() }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.1.2-neoforge:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.1-neoforge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.1-neoforge")
            }
        }
    }

    version("26.2") {
        common {
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-26.2-common:2.0.7")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.2-neoforge")
        }
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.161.0+26.2")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.2-fabric:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.2-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.2-fabric")
            }
        }
        neoforge {
            loaderVersion = "26.2.0.93"
            rawProject { gameTests() }
            rawProject {
                configurations.configureEach { exclude(mapOf("group" to "curse.maven", "module" to "curios-309927")) }
            }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.2-neoforge:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.2-neoforge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.2-neoforge")
            }
        }
    }

    version("26.3") {
        common {
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-26.3-common:2.0.7")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.3-neoforge")
        }
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.165.0+26.3")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.3-fabric:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.3-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.3-fabric")
            }
        }
        neoforge {
            loaderVersion = "26.3.0.99"
            rawProject { gameTests() }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.3-neoforge:2.0.7")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.7+26.3-neoforge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.7+26.3-neoforge")
            }
        }
    }

    version("26.4") {
        minecraftVersions("26.4", "26.4.1")
        common {
            modCompileOnly("com.leclowndu93150.baguettelib:baguettelib-26.4-common:2.0.9")
            modCompileOnly("dev.isxander:yet-another-config-lib:3.9.12+26.4-neoforge")
        }
        fabric {
            loaderVersion = "0.20.1"
            rawProject { gameTests() }
            fabricApi("0.169.4+26.4")
            publishingDependencies { requires("fabric-api") }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.4-fabric:2.0.9")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.12+26.4-fabric")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.12+26.4-fabric")
            }
        }
        neoforge {
            loaderVersion = "26.4.0.31-beta"
            rawProject { gameTests() }
            dependencies {
                modImplementation("com.leclowndu93150.baguettelib:baguettelib-26.4-neoforge:2.0.9")
                modCompileOnly("dev.isxander:yet-another-config-lib:3.9.12+26.4-neoforge")
                modRuntimeOnly("dev.isxander:yet-another-config-lib:3.9.12+26.4-neoforge")
            }
        }
    }
}

fun Project.gameTests() {
    val sourceSets = the<SourceSetContainer>()
    val main = sourceSets.getByName("main")
    val gametest = sourceSets.create("gametest") {
        java.srcDir("../common/src/gametest/java")
        resources.srcDir("../common/src/gametest/resources")
        compileClasspath += main.compileClasspath + main.output
        runtimeClasspath += main.runtimeClasspath + main.output
    }
    val runDirectory = file("runs/${parent!!.name}/$name/gametest")

    extensions.findByType<LoomGradleExtensionAPI>()?.apply {
        mods.maybeCreate("libertyvillagers").sourceSet(main)
        mods.maybeCreate("libertyvillagers_gametest").sourceSet(gametest)
        runs.create("gameTestServer") {
            server()
            source(gametest)
            runDir(relativePath(runDirectory))
            vmArg("-Dfabric-api.gametest")
            vmArg("-Dfabric-api.gametest.report-file=${layout.buildDirectory.file("gametest/report.xml").get().asFile}")
        }
    }
    extensions.findByType<NeoForgeExtension>()?.apply {
        mods.getByName("libertyvillagers").sourceSet(gametest)
        runs.create("gameTestServer") {
            type.set("gameTestServer")
            sourceSet.set(gametest)
            gameDirectory.set(runDirectory)
        }
    }
    extensions.findByType<LegacyForgeExtension>()?.apply {
        mods.getByName("libertyvillagers").sourceSet(gametest)
        runs.create("gameTestServer") {
            type.set("gameTestServer")
            sourceSet.set(gametest)
            gameDirectory.set(runDirectory)
            systemProperty("forge.enabledGameTestNamespaces", "libertyvillagers")
        }
    }
}
