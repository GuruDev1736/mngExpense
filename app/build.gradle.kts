plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.guruprasad.mngexpense"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.guruprasad.mngexpense"
        minSdk = 24
        targetSdk = 37
        versionCode = 8
        versionName = "1.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Crash reports on by default (each build type can override this below)
        manifestPlaceholders["crashlyticsEnabled"] = true
    }

    buildTypes {
        debug {
            // Separate app ID so the debug build installs next to the Play Store app
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // Debug crashes are reported too, to the separate ".debug" app in Firebase,
            // so they never mix with Play Store crashes. Set to false to turn this off.
            manifestPlaceholders["crashlyticsEnabled"] = true
            // Pseudo-languages for testing translations: set the phone (or the app) to
            // "English (XA)" to see every translated text accented and ~30% longer, so text
            // still hard-coded in English and layouts too tight for Marathi/Hindi stand out
            isPseudoLocalesEnabled = true
        }
        release {
            optimization {
                enable = true
                // No `packageScope` restriction: limiting R8 to androidx/kotlin packages made it
                // move a Kotlin-stdlib subclass out of its package while its package-private
                // superclass stayed behind → IllegalAccessError on every release launch.
            }
        }
    }
    lint {
        // A string added in English but not translated into Marathi and Hindi stops the
        // release build (lintVital runs fatal checks on every release build)
        fatal += "MissingTranslation"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics) // Which screens and features are used
    implementation(libs.firebase.auth) // Optional account: email + password, Google
    implementation(libs.firebase.database) // Name and email of signed-in users
    implementation(libs.androidx.credentials) // Google's account picker
    implementation(libs.androidx.credentials.play.services) // the same, on Android 13 and older
    implementation(libs.googleid)
    implementation(libs.play.app.update) // Google Play in-app updates
    implementation(libs.play.review) // Google Play in-app review ("Rate this app")
    // Not used directly: Google Play services (via Firebase and Play libraries) still ask for
    // fragment 1.1.0, which Play Console flags as outdated. This lifts it to a current version.
    implementation(libs.androidx.fragment)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("androidx.navigation3:navigation3-runtime:1.2.1")
    implementation("androidx.navigation3:navigation3-ui:1.2.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    //icons

    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
}