plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

version = "1.0.0"
java { toolchain.languageVersion.set(JavaLanguageVersion.of(8)) }

loom {
    runConfigs { remove(getByName("server")) }
    forge { pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter()) }
}

repositories { mavenCentral() }

val shadowImpl: Configuration by configurations.creating {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
    shadowImpl("javazoom:jlayer:1.0.1") // leitor de MP3
}

tasks.withType(JavaCompile::class) { options.encoding = "UTF-8" }
tasks.withType(org.gradle.jvm.tasks.Jar::class) { archiveBaseName.set("musicplayer") }

tasks.shadowJar {
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    archiveClassifier.set("dev")
    configurations = listOf(shadowImpl)
    relocate("javazoom", "com.musica.libs.javazoom")
}

val remapJar by tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    from(tasks.shadowJar)
    input.set(tasks.shadowJar.get().archiveFile)
}

tasks.jar {
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    archiveClassifier.set("sem-libs")
}

tasks.assemble.get().dependsOn(tasks.remapJar)
