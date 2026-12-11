import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
}

android {
    namespace = "com.tokobangunan.buildcraft"
    // SceneView 4.79.0 mensyaratkan compileSdk 37; Compose 1.13 (BOM 2026.12.00) mensyaratkan
    // minimal 37.1. Dipakai platform stabil terbaru 37.2 (tidak mengubah perilaku runtime).
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.tokobangunan.buildcraft"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    // SceneView & kotlin-math dikirim sebagai bytecode Java 21 dengan fungsi inline publik,
    // sehingga target Java dan Kotlin harus 21.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        // BuildConfig.PLACES_API_KEY diisi Secrets Gradle Plugin.
        buildConfig = true
    }
    // Fase 7: screenshot tema terang/gelap di JVM (Robolectric, grafis native) — tanpa emulator.
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // Robolectric gagal memuat android-all bila path ~/.m2 mengandung spasi (Windows:
                // "C:\Users\Nama Pengguna" → %20). Cache-nya ditaruh di Gradle user home.
                it.systemProperty("maven.repo.local", File(gradle.gradleUserHomeDir, "robolectric-m2").path)
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.camera.core.ExperimentalGetImage"
        )
    }
}

// API key Google Places (New): isi PLACES_API_KEY di secrets.properties (root proyek, di .gitignore).
// local.defaults.properties (di-commit) berisi nilai pengganti agar build tetap jalan tanpa key.
secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "local.defaults.properties"
}

ksp {
    // Ekspor skema Room (app/schemas) agar SQL migrasi bisa diuji terhadap skema hasil Room.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // AndroidX & Lifecycle
    implementation("androidx.core:core-ktx:1.19.1")
    val lifecycleVersion = "2.11.1"
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVersion")
    implementation("androidx.activity:activity-compose:1.13.0")

    // Jetpack Compose & Material 3
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    testImplementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // AR: SceneView (ARCore + Filament). Sudah termasuk modul 3D dan ARCore (transitif).
    implementation("io.github.sceneview:arsceneview:4.79.0")

    // UI dasar: gambar thumbnail produk/warna/tekstur & penyimpanan flag onboarding
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("androidx.datastore:datastore-preferences:1.3.0")

    // CameraX (khusus layar Scanner; layar AR memakai sesi ARCore milik SceneView)
    val cameraVersion = "1.7.0"
    implementation("androidx.camera:camera-core:$cameraVersion")
    implementation("androidx.camera:camera-camera2:$cameraVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraVersion")
    implementation("androidx.camera:camera-view:$cameraVersion")

    // Google ML Kit (Barcode Scanning & Text Recognition OCR)
    implementation("com.google.android.gms:play-services-mlkit-barcode-scanning:18.3.1")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.2")

    // Room Database
    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Fase 6: lokasi, toko terdekat (Places SDK New), link beli (Custom Tabs)
    implementation("com.google.android.gms:play-services-location:21.4.0")
    implementation("com.google.android.libraries.places:places:6.1.0")
    implementation("androidx.browser:browser:1.10.0")

    // Coroutines & Utilities
    val coroutinesVersion = "1.11.0"
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutinesVersion")
    // Task.await() untuk Places & Fused Location (versi sama dengan coroutines-android)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:$coroutinesVersion")
    implementation("com.google.code.gson:gson:2.11.0")

    // Unit Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion")
    testImplementation("org.mockito:mockito-core:5.12.0")
    // Fase 7: screenshot test Compose di JVM (lihat ScreenshotTest)
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
