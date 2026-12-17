plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization) // @Serializable: navigation routes and JSON
    alias(libs.plugins.ksp) // runs Room's code generator: it writes the code behind @Dao and @Database
}

android {
    namespace = "com.etraveli.wanderlist"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.etraveli.wanderlist"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // Runs the tests in src/androidTest on a phone or emulator
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    // Two editions of the same app, each with its own look. The code in src/main is shared;
    // src/ocean and src/sunset add or replace files for one edition only.
    flavorDimensions += "edition"
    productFlavors {
        create("ocean") {
            dimension = "edition"
            applicationIdSuffix = ".ocean" // a different id = a separate app on the phone
        }
        create("sunset") {
            dimension = "edition"
            applicationIdSuffix = ".sunset"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // The BOM picks matching versions for all Compose libraries
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.room3.external.antlr)
    implementation(libs.common)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Networking: Ktor client + JSON
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Images (Coil uses the Ktor client above to download them)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.ktor3)

    // Small key-value storage: favourites, the theme and the time of the last download
    implementation(libs.androidx.datastore.preferences)

    // Room: a real database (SQLite) on the phone, with tables, queries and relations
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx) // suspend functions and Flow in DAOs
    ksp(libs.androidx.room.compiler)       // generates the code for our @Dao and @Database classes

    // Day 7: tests.
    // testImplementation = tests in src/test: run on your computer (the JVM), in milliseconds
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test) // runTest, a test clock for coroutines
    testImplementation(libs.turbine)                 // collect a Flow in a test, one value at a time
    testImplementation(libs.ktor.client.mock)        // a pretend server instead of the internet

    // androidTestImplementation = tests in src/androidTest: run on a phone or emulator
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core) // Compose tests tap through it; 3.7+ for new Android versions
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4) // createComposeRule, onNodeWithText ...
    debugImplementation(libs.androidx.compose.ui.test.manifest)      // an empty Activity for the Compose tests


    // IMplements the osmoid dependancy
    implementation(libs.osmdroid.android)
}
