plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.navigation.safe.args)

}

android {
    namespace = "com.example.smartprinter"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.smartprinter"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.print)
    implementation(libs.play.services.ads.api)
    implementation(libs.gms.play.services.ads.api)
    implementation(libs.androidx.lifecycle.process)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.tbuonomo:dotsindicator:5.1.0")

    val cameraxVersion = "1.5.3" // stable current version

    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion") // for PreviewView
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.burhanrashid52:photoeditor:3.0.2")


    implementation("androidx.print:print:1.1.0")
    implementation("com.vanniktech:android-image-cropper:4.7.0")


}