plugins {
    application
}

val lwjglVersion = "2.9.3"
val windowsNatives: Configuration by configurations.creating

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.lwjgl.lwjgl:lwjgl:$lwjglVersion") { isTransitive = false }
    implementation("org.slick2d:slick2d-core:1.0.2") { isTransitive = false }
    implementation("org.jcraft:jorbis:0.0.17")
    implementation("org.l33tlabs.twl:pngdecoder:1.0")
    implementation("net.java.dev.jna:jna:4.5.2")
    implementation("com.microsoft.onnxruntime:onnxruntime:1.32.0")
    windowsNatives("org.lwjgl.lwjgl:lwjgl-platform:$lwjglVersion:natives-windows") { isTransitive = false }
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

sourceSets {
    main {
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(emptyList<String>())
    }
}

tasks.compileJava {
    options.encoding = "ISO-8859-1"
}

application {
    mainClass = "xaos.launcher.Launcher"
}

// The game reads its data from the working folder, so it runs from a copy
// The game files in this repository. Original art, font and sound stay out, also
// when somebody has put them in "src".
val gameFiles = copySpec {
    from("src") {
        include("*.ini", "data/**")
        exclude("data/graphics/**", "data/graphics-2x/**", "data/audio/**", "data/fonts/**")
    }
}

val gameFolder by tasks.registering(Copy::class) {
    with(gameFiles)
    into(layout.buildDirectory.dir("game"))
}

val nativesFolder by tasks.registering(Copy::class) {
    val os = System.getProperty("os.name").lowercase()
    val platform = if (os.contains("win")) "windows" else if (os.contains("mac")) "osx" else "linux"
    val natives = configurations.detachedConfiguration(
        dependencies.create("org.lwjgl.lwjgl:lwjgl-platform:$lwjglVersion:natives-$platform")
    )
    from({ natives.map { zipTree(it) } }) { exclude("META-INF/**") }
    into(layout.buildDirectory.dir("natives"))
}

tasks.named<JavaExec>("run") {
    dependsOn(gameFolder, nativesFolder)
    workingDir = layout.buildDirectory.dir("game").get().asFile
    systemProperty("java.library.path", layout.buildDirectory.dir("natives").get().asFile.path)
    for (name in listOf("towns.debug", "towns.steamFolder", "towns.userHome")) {
        System.getProperty(name)?.let { systemProperty(name, it) }
    }
}

// Java runtime for the Windows zip. On Windows it comes from the JDK that runs
// the build. Elsewhere, pass -PwindowsJdk=<unpacked Windows JDK, same version>.
val windowsRuntime by tasks.registering(Exec::class) {
    val jdk = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath.asFile
    val windowsJdk = file(providers.gradleProperty("windowsJdk").getOrElse(jdk.path))
    val output = layout.buildDirectory.dir("windows-runtime").get().asFile

    inputs.dir(windowsJdk.resolve("jmods"))
    outputs.dir(output)
    doFirst {
        delete(output)
    }
    commandLine(
        jdk.resolve("bin/jlink").path,
        "--module-path", windowsJdk.resolve("jmods").path,
        "--add-modules", "java.desktop,java.logging,jdk.unsupported",
        "--strip-debug", "--no-header-files", "--no-man-pages", "--compress", "zip-6",
        "--output", output.path
    )
}

// ONNX Runtime upscales the art. Its jar holds the libraries for every system,
// which would triple the size of the download, so only the Windows ones go in,
// next to the other libraries.
val onnxRuntimeFiles = files(configurations.runtimeClasspath).filter { it.name.startsWith("onnxruntime") }
val onnxRuntimeJar by tasks.registering(Jar::class) {
    archiveFileName = "onnxruntime.jar"
    destinationDirectory = layout.buildDirectory.dir("windows-libs")
    from({ onnxRuntimeFiles.map { zipTree(it) } }) {
        exclude("ai/onnxruntime/native/**", "META-INF/MANIFEST.MF")
    }
}

tasks.register<Zip>("windowsZip") {
    group = "distribution"
    description = "Builds the ready-to-play Windows download."
    archiveFileName = "Towns-windows.zip"
    destinationDirectory = layout.buildDirectory
    into("Towns") {
        from("packaging/windows")
        from("LICENSE")
        into("app") {
            from(tasks.jar)
            from(configurations.runtimeClasspath.map { files -> files.filter { !it.name.startsWith("onnxruntime") } })
            from(onnxRuntimeJar)
        }
        into("natives") {
            from({ windowsNatives.map { zipTree(it) } }) { include("*64.dll") }
            from({ onnxRuntimeFiles.map { zipTree(it).matching { include("ai/onnxruntime/native/win-x64/*.dll") }.files } })
        }
        // Not build/game: once the game has run, that holds the original art.
        into("game") { with(gameFiles) }
        into("runtime") { from(windowsRuntime) }
    }
}
