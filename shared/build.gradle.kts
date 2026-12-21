plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("io.github.youndie.sborka.kmp")
    id("io.github.youndie.sborka.lint")
    // Mutation testing (kaputt, through sborka): nothing is instrumented until `mutationTest` is
    // named; then the lines changed since origin/main are.
    id("io.github.youndie.sborka.mutation")
    id("io.github.youndie.sborka.publish")
}

// :agent exposes this module through `api`, so it has to be resolvable for anyone
// consuming the agent from a Maven repository.
// The repository this publishes to is no longer named here. It used to be read from `REPOSILITE_URL`
// with the note that "a public build file is a poor place to publish the location of a private Maven
// repository" — and the address is now in the public source of `io.github.youndie.sborka`, together
// with the six repositories that have already migrated, so keeping it out of THIS file conceals
// nothing that is still concealed. `sborka.publish` declares it, and `sborka.snapshotRepository`
// overrides it if that ever needs to change.

kotlin {
    withSourcesJar()

    jvm()

    macosArm64()
    linuxX64()
    linuxArm64()

    // Apple mobile. The agent is a library that ends up inside somebody else's client, and an
    // iOS build had nowhere to send a record at all (issue #16).
    iosArm64()
    iosSimulatorArm64()

    // An app's targets (research-clients K6, M-145). Android as a target of its own rather than the
    // jvm variant Gradle would otherwise hand an Android build: that variant drags CIO into the app
    // and has nowhere to hang the lifecycle the agent needs there (K5). The browser is wasmJs, which
    // is what a Compose app on the web compiles to; plain js waits for a consumer.
    androidLibrary {
        namespace = "io.github.youndie.tracy.shared"
        compileSdk = 37
        minSdk = 24
    }
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
            // API paths are declared here, typed: both sides take the same contract.
            api(ktorLibs.resources)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
