import com.cleanroommc.gradle.api.ext.CleanroomExtension

val cleanroom = extensions.getByType<CleanroomExtension>()

repositories {
    // CleanroomGradle supplies CleanroomMC, Mojang and Maven Central.
    exclusiveContent {
        forRepository { maven("https://curse.cleanroommc.com") { name = "CleanroomCurseMaven" } }
        filter { includeGroup("curse.maven") }
    }
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
    exclusiveContent {
        forRepository {
            ivy("https://github.com/Refitbench/CodeChickenLib/releases/download") {
                name = "CodeChickenLibReleases"
                patternLayout { artifact("[revision]/[artifact]-[revision]-universal.[ext]") }
                metadataSources { artifact() }
            }
        }
        filter { includeModule("codechicken.lib", "codechickenlib") }
    }
    // CleanroomGradle's CleanroomMC repository doesn't serve JEI's group.
    maven("https://maven.cleanroommc.com") {
        name = "CleanroomJei"
        content { includeGroup("mezz") }
    }
    // CleanroomGradle's own property: lets mavenLocal() serve the groups of its exclusive repositories too.
    if (providers.gradleProperty("cg.repos.enableLocal").orElse("false").get().toBoolean()) mavenLocal()
}

dependencies {
    // SRG Mod (deobfuscated by CleanroomGradle): add("implementation", cleanroom.deobf("curse.maven:had-enough-items-557549:4543375"))
    // Local SRG Mod: add("compileOnly", cleanroom.deobf(files("libs/other-mod.jar")))
    // MCP development jar: add("implementation", "group:artifact:version:dev")
    // Ordinary library: add("implementation", "group:artifact:version")
    // Embedded jar: add("contain", "group:artifact:version")
    // Shaded library (enable_shadow=true): add("shade", "group:artifact:version")
    // Relocation rules go in extra.gradle.kts.
    fun version(name: String) = providers.gradleProperty(name).get()
    add("implementation", "org.scala-lang:scala3-library_3:${version("scala_version")}")
    add("implementation", cleanroom.deobf("codechicken.lib:codechickenlib:${version("ccl_version")}"))
    add("compileOnly", cleanroom.deobf("mezz:jei:${version("jei_version")}@jar"))
    if (providers.gradleProperty("jei_smoke").orElse("false").get().toBoolean()) {
        add("runtimeOnly", cleanroom.deobf("mezz:jei:${version("jei_version")}@jar"))
    }
    add("runtimeOnly", (cleanroom.deobf("curse.maven:scalar-1012168:${version("scalar_file")}") as ModuleDependency)
        .apply { isTransitive = false })
}
