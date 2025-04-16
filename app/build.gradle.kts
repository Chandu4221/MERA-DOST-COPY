plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.navigation.safe.args.plugin)
    alias(libs.plugins.google.gms.google.services)
    id("kotlin-parcelize")
    alias(libs.plugins.google.firebase.crashlytics)
}

android {
    namespace = "com.meradost"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.meradost"
        minSdk = 24
        targetSdk = 34
        versionCode = 11 // VERSION UPDATED ON 16-APR-25 , PREV_RELEASE_VERSION = 10
        versionName = "1.0.6" // VERSION UPDATED ON 16-APR-25, PREV_VERSION_NAME = 1.0.5

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // TODO: REPLACE THIS URL
//            buildConfigField("String", "BASE_URL", "\"http://198.38.84.33:8080/meradost/\"")
//            buildConfigField("String", "IMAGE_BASE_URL", "\"http://198.38.84.33/\"")
            buildConfigField("String", "BASE_URL", "\"https://www.meradost.co/api/\"")
            buildConfigField("String", "IMAGE_BASE_URL", "\"https://www.meradost.co/\"")

        }
        debug {
            // TODO: REPLACE THIS URL
//            buildConfigField("String", "BASE_URL", "\"http://198.38.84.33:8080/meradost/\"")
//            buildConfigField("String", "IMAGE_BASE_URL", "\"http://198.38.84.33/\"")
            buildConfigField("String", "BASE_URL", "\"https://www.meradost.co/api/\"")
            buildConfigField("String", "IMAGE_BASE_URL", "\"https://www.meradost.co/\"")

        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        // ENABLE VIEW BINDING
        viewBinding = true
        // ENABLE BUILD CONFIG
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.play.services.basement)
    implementation(libs.androidx.hilt.common)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
//    implementation("com.github.chrisbanes:photoView:2.3.0")
    implementation(libs.zoomy)


    // === A ===
    // ANNOTATION PROCESSOR
    kapt(libs.androidx.lifecycle.compiler)

    // === D ===
    // DAGGER HILT ANDROID
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    // DATA STORE PREFERENCES
    implementation(libs.datastore.preferences)

    // === E ===
    // EASY VALIDATION
    implementation(libs.easyvalidation.core)

    // === F ===
    // FIREBASE BOM
    implementation(platform(libs.google.firebase.bom))
    implementation(libs.google.firebase.database)
    implementation(libs.google.firebase.crashlytics)
    implementation(libs.google.firebase.messaging)

//    implementation(libs.firebase.database)

    // === G ===
    // GSON
    implementation(libs.gson)
    // GSON CONVERTER
    implementation(libs.gson.converter)
    // GLIDE
    implementation(libs.glide)
    // Skip this if you don't want to use integration libraries or configure Glide.
    // kapt("com.github.bumptech.glide:compiler:4.14.2")
    kapt(libs.glide.compiler)


    // === K ===
    // KOTLIN COROUTINES
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.activity.ktx)


    // === L ===
    // LIVE DATA
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)


    // === M ===
    // MATERIAL DESIGN (MANDATORY)
    implementation(libs.material)

    // MEDIA PLAYER
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)

    // === N ===
    // NAVIGATION
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // === O ===
    // OKHTTP BOM
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // === P ===

    // === R ===
    // RETROFIT
    implementation(libs.retrofit)
    // === RECYCLERVIEW ===
    implementation(libs.androidx.recyclerview)
    // === ROOM DATABASE ===
    val room_version = "2.6.1"
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt("androidx.room:room-compiler:$room_version")

    // === S ===
    // SPLASH SCREEN
    implementation(libs.androidx.core.splashscreen)
    // SWIPE TO REFRESH
    implementation(libs.androidx.swiperefreshlayout)

    // === T ===
    // TIME AGO
    implementation(libs.timeago)


    // === V ===
    // VIEWMODEL
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    // VIEWPAGER2
    implementation(libs.androidx.viewpager2)

    // === W ===
    // WORK MANAGER
    implementation(libs.androidx.work.runtime.ktx)
    // HILT WORK
    implementation(libs.androidx.hilt.work)
    kapt(libs.androidx.hilt.compiler)

    // === Y ===
    implementation("com.github.yalantis:ucrop:2.2.9")


    // LEAK CANARY
    // debugImplementation(libs.leakcanary.android)

}

// Allow references to generated code
kapt {
    correctErrorTypes = true
}