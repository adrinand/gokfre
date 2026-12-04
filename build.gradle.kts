@file:OptIn(ExperimentalComposeLibrary::class)

import org.gradle.language.jvm.tasks.ProcessResources
import org.jetbrains.compose.ExperimentalComposeLibrary
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

group = "com.adrinand"

val defaultVersion = "1.0.1"
val appVersion = providers.gradleProperty("version").orElse(defaultVersion).get()
version = appVersion

val rcMatch = Regex("""^(\d+\.\d+\.\d+)-rc(\.\d+)?$""").matchEntire(appVersion)
val baseVersion = rcMatch?.groupValues?.get(1) ?: appVersion
val rcSuffix = rcMatch?.groupValues?.get(2).orEmpty()
val nativeLinuxVersion = if (rcMatch != null) "$baseVersion~rc$rcSuffix" else appVersion
val isLinux = System.getProperty("os.name").lowercase().contains("linux")

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kover)
}

require(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_25)) {
    "Gokfre must be built with JDK 25 or newer; Gradle is running on ${JavaVersion.current()}"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    sourceCompatibility = JavaVersion.VERSION_22
    targetCompatibility = JavaVersion.VERSION_22
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_22)
    }
}

sourceSets {
    create("e2e") {
        kotlin.srcDir("src/e2e/kotlin")
        compileClasspath += sourceSets.main.get().output + sourceSets.test.get().output + configurations.testRuntimeClasspath.get()
        runtimeClasspath += sourceSets.main.get().output + sourceSets.test.get().output + configurations.testRuntimeClasspath.get()
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(libs.jna.platform)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.dorkbox.systemtray)
    implementation(libs.dbus.java.core)
    implementation(libs.dbus.java.transport.native.unixsocket)
    implementation(libs.compose.material3)
    runtimeOnly(libs.slf4j.nop)

    // Kotest (unit tests)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)

    // ─── Compose UI Tests ───
    // Desktop runtime for tests
    testImplementation(compose.desktop.currentOs)

    // Core UI test API (provides `androidx.compose.ui.test` package)
    testImplementation(compose.uiTest)

    // JUnit4 integration (provides `createComposeRule`)
    testImplementation(compose.desktop.uiTestJUnit4)

    // JUnit4 runtime (for @Test, @Rule)
    testImplementation("junit:junit:4.13.2")

    // MockK for stubbing dependencies in unit tests
    testImplementation(libs.mockk)

    // Allows JUnit4 tests to run on the JUnit5 platform
    testImplementation("org.junit.vintage:junit-vintage-engine:5.12.2")

    // E2E tests use JUnit Jupiter directly.
    add("e2eImplementation", "org.junit.jupiter:junit-jupiter:5.12.2")
}

val rustDir = layout.projectDirectory.dir("lib/gokfre-hotkey")
val rustReleaseSo = rustDir.file("target/release/libgokfre_hotkey.so")
val rustLibsDir = layout.buildDirectory.dir("rust-libs")

val buildRustRelease by tasks.registering(Exec::class) {
    group = "rust"
    description = "Build the Rust hotkey library in release mode"
    workingDir = rustDir.asFile
    commandLine("cargo", "build", "--release")
    inputs.dir(rustDir.dir("src"))
    outputs.file(rustReleaseSo)
    onlyIf { isLinux }
}

val copyRustLib by tasks.registering(Copy::class) {
    group = "rust"
    description = "Copy the Rust hotkey shared library to build/rust-libs"
    dependsOn(buildRustRelease)
    from(rustReleaseSo)
    into(rustLibsDir)
    onlyIf { isLinux }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(copyRustLib)
    if (isLinux) {
        from(rustReleaseSo) {
            into("linux-x86-64")
            rename { "libgokfre_hotkey.so" }
        }
        from(rustReleaseSo) {
            into("linux-x86_64")
            rename { "libgokfre_hotkey.so" }
        }
        from(rustReleaseSo) {
            into("linux-aarch64")
            rename { "libgokfre_hotkey.so" }
        }
        // Fallback location used by the manual extraction in GokfreHotkeyNative
        from(rustReleaseSo) {
            into("natives/linux-x86-64")
            rename { "libgokfre_hotkey.so" }
        }
        from(rustReleaseSo) {
            into("natives/linux-aarch64")
            rename { "libgokfre_hotkey.so" }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.adrinand.gokfre.MainKt"
        jvmArgs +=
            listOf(
                "--add-opens=java.desktop/java.awt=ALL-UNNAMED",
                "--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED",
                "--enable-native-access=ALL-UNNAMED",
            )
        if (!isLinux) {
            jvmArgs +=
                listOf(
                    "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED",
                    "--add-opens=java.desktop/sun.lwawt.macosx=ALL-UNNAMED",
                )
        }
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "gokfre"
            packageVersion = baseVersion
            description = "A keyboard-driven tiling window manager"
            copyright = "© 2026 adrinand"
            vendor = "adrinand"

            macOS {
                bundleID = "com.adrinand.gokfre"
                iconFile.set(project.file("src/main/resources/gokfre.icns"))
                dmgPackageVersion = baseVersion
                infoPlist {
                    extraKeysRawXml =
                        """
                        <key>LSUIElement</key>
                        <true/>
                        """.trimIndent()
                }
            }

            linux {
                iconFile.set(project.file("src/main/resources/gokfre.png"))
                debPackageVersion = nativeLinuxVersion
                rpmPackageVersion = nativeLinuxVersion
            }
        }
    }
}

detekt {
    config.from("detekt.yml")
    autoCorrect = true
    ignoreFailures = false
}

kover {
    currentProject {
        instrumentation {
            disabledForTestTasks.add("e2e")
        }
        sources {
            excludedSourceSets.add("e2e")
        }
    }
    reports {
        filters {
            excludes {
                // App bootstrap and OS-specific integration code: not unit-testable headless,
                // covered by functional tests (core.screen) and per-OS integration tests (providers, window, tray).
                classes(
                    "com.adrinand.gokfre.MainKt*",
                    "com.adrinand.gokfre.ComposableSingletons*",
                    "com.adrinand.gokfre.ui.ApplicationState*",
                    "com.adrinand.gokfre.ui.ApplicationRootKt*",
                    "com.adrinand.gokfre.core.screen.*",
                    "com.adrinand.gokfre.core.startup.*",
                    "com.adrinand.gokfre.core.hotkey.LinuxEvdevHotkeyProvider*",
                    "com.adrinand.gokfre.core.hotkey.JnaCarbonHotkeyBinding*",
                    "com.adrinand.gokfre.core.hotkey.GokfreHotkeyNative*",
                    "com.adrinand.gokfre.core.hotkey.InputDevicePermissionChecker",
                    "com.adrinand.gokfre.ui.GokfreWindowKt*",
                    "com.adrinand.gokfre.ui.GokfreTrayKt*",
                    "com.adrinand.gokfre.ui.TrayIconKt*",
                    "com.adrinand.gokfre.ui.tray.*",
                    "com.adrinand.gokfre.ui.GlobalHotkeyRegistration*",
                )
            }
        }
        verify {
            rule {
                minBound(85)
            }
        }
    }
}

ktlint {
    filter {
        exclude { element -> element.file.path.contains("generated/") }
    }
    outputToConsole.set(true)
    ignoreFailures.set(false)
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(22)
    }

    withType<dev.detekt.gradle.Detekt>().configureEach {
        jvmTarget.set("22")
    }

    withType<Test> {
        useJUnitPlatform()
        testLogging.events("passed", "skipped", "failed", "standardOut", "standardError")
        outputs.upToDateWhen { false }
        ignoreFailures = false
        dependsOn(copyRustLib)
        systemProperty("jna.library.path", rustLibsDir.get().asFile.absolutePath)
        jvmArgs("--enable-native-access=ALL-UNNAMED")
        if (!isLinux) {
            jvmArgs(
                "--add-opens=java.desktop/java.awt=ALL-UNNAMED",
                "--add-opens=java.desktop/sun.lwawt=ALL-UNNAMED",
                "--add-opens=java.desktop/sun.lwawt.macosx=ALL-UNNAMED",
            )
        }
    }

    named("check") {
        dependsOn("ktlintCheck", "detekt", "test", "koverVerify")
    }

    val e2e by registering(Test::class) {
        description = "Runs end-to-end tests that require a real desktop environment"
        group = "verification"
        testClassesDirs = sourceSets["e2e"].output.classesDirs
        classpath = sourceSets["e2e"].runtimeClasspath
        shouldRunAfter("test")
        // The tray is not under test and dorkbox aborts the JVM when a bare
        // compositor session cannot initialize GTK for AppIndicator.
        environment("GOKFRE_DISABLE_TRAY", "1")
    }
}

tasks.register("printVersion") {
    group = "help"
    description = "Prints the project version"
    doLast {
        println(project.version)
    }
}

tasks.register<Exec>("installGnomeExtension") {
    group = "distribution"
    description = "Installs the GNOME Shell extension for native Wayland support"
    commandLine(
        "bash",
        "-c",
        """
        install -d "${System.getProperty("user.home")}/.local/share/gnome-shell/extensions/gokfre@adrinand"
        cp -r extensions/gnome/gokfre@adrinand/* "${System.getProperty("user.home")}/.local/share/gnome-shell/extensions/gokfre@adrinand/"
        echo "GNOME Shell extension installed. Log Out and enable it using: gnome-extensions enable gokfre@adrinand"
        """.trimIndent(),
    )
}
