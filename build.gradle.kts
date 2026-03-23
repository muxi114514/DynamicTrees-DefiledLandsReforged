import java.time.Instant
import java.time.format.DateTimeFormatter

fun property(key: String) = project.findProperty(key).toString()

plugins {
    id("java")
    id("net.minecraftforge.gradle")
    id("org.parchmentmc.librarian.forgegradle")
    id("idea")
}

val modName = property("modName")
val modId = property("modId")
val modVersion = property("modVersion")
val mcVersion = property("mcVersion")

version = "$mcVersion-$modVersion"
group = property("group")

repositories {
    maven("https://ldtteam.jfrog.io/ldtteam/modding/")
    flatDir { dir("libs") }
}

minecraft {
    mappings("parchment", "${property("mappingsVersion")}-$mcVersion")

    runs {
        create("client") {
            workingDirectory = file("run").absolutePath
            property("forge.logging.markers", "SCAN,REGISTRIES,REGISTRYDUMP")
            property("forge.logging.console.level", "debug")
            mods { create(modId) { source(sourceSets.main.get()) } }
        }
        create("server") {
            workingDirectory = file("run-server").absolutePath
            property("forge.logging.markers", "SCAN,REGISTRIES,REGISTRYDUMP")
            property("forge.logging.console.level", "debug")
            mods { create(modId) { source(sourceSets.main.get()) } }
        }
    }
}

dependencies {
    minecraft("net.minecraftforge:forge:${mcVersion}-${property("forgeVersion")}")

    // Dynamic Trees - 必需依赖
    implementation(fg.deobf("libs:DynamicTrees-1.20.1:${property("dynamicTreesVersion")}"))

    // Defiled Lands - 编译期依赖（引用方块注册）
    compileOnly(fg.deobf("libs:defiledlands-forge:1.5-1.20.1"))
}

tasks.jar {
    manifest.attributes(
        "Specification-Title" to modName,
        "Specification-Vendor" to "lykrast",
        "Specification-Version" to "1",
        "Implementation-Title" to modName,
        "Implementation-Version" to project.version,
        "Implementation-Vendor" to "lykrast",
        "Implementation-Timestamp" to DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    )
    archiveBaseName.set(modName)
    finalizedBy("reobfJar")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

tasks.withType<ProcessResources> {
    val props = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to "$mcVersion-$modVersion",
        "mc_version" to mcVersion,
        "forge_version_range" to "[47,)",
        "loader_version_range" to "[47,)"
    )
    inputs.properties(props)
    filesMatching("META-INF/mods.toml") { expand(props) }
}
