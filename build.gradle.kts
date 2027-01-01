plugins {
    java
    id("gg.essential.loom") version "1.15.54"
}

val minecraftVersion = "1.8.9"

group = "com.sxilverr.unchangedworld"
version = System.getenv("VERSION") ?: property("mod_version").toString()
base.archivesName.set("unchangedworld-forge")

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

repositories {
    maven("https://repo.spongepowered.org/repository/maven-public/")
    maven("https://www.cursemaven.com") {
        content {
            includeGroup("curse.maven")
        }
    }
}

val shade: Configuration by configurations.creating
configurations.implementation {
    extendsFrom(shade)
}

loom {
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
        mixinConfig("mixins.unchangedworld.json")
    }
    mixin {
        useLegacyMixinAp.set(true)
        defaultRefmapName.set("mixins.unchangedworld.refmap.json")
    }
    runs {
        configureEach {
            programArgs("--tweakClass", "org.spongepowered.asm.launch.MixinTweaker")
        }
        named("server") {
            runDir("run/server")
        }
    }
}

sourceSets.main {
    output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory })
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings("de.oceanlabs.mcp:mcp_stable:22-$minecraftVersion")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
    shade("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
        isTransitive = false
    }
    modCompileOnly("curse.maven:biomes-o-plenty-220318:2293344")
    annotationProcessor("org.spongepowered:mixin:0.8.5-SNAPSHOT:processor")
}

tasks.compileJava {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val values = mapOf(
        "modId" to "unchangedworld",
        "modName" to "Unchanged World",
        "modVersion" to project.version.toString(),
        "minecraftVersion" to minecraftVersion
    )
    inputs.properties(values)
    filesMatching("mcmod.info") {
        expand(values)
    }
}

tasks.jar {
    archiveClassifier.set("dev")
    from({ shade.map { zipTree(it) } }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/MANIFEST.MF", "META-INF/maven/**", "META-INF/services/javax.annotation.processing.Processor")
        rename("LICENSE.txt", "LICENSE-mixin.txt")
    }
    manifest.attributes(
        "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
        "TweakOrder" to "0",
        "MixinConfigs" to "mixins.unchangedworld.json",
        "FMLCorePluginContainsFMLMod" to "true",
        "ForceLoadAsMod" to "true"
    )
}

tasks.remapJar {
    archiveClassifier.set(minecraftVersion)
}
