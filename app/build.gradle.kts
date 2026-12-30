plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.gute.gastrovote"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.gute.gastrovote"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    val workVersion = "2.12.0"
    //noinspection UseTomlInstead
    implementation("androidx.work:work-runtime:$workVersion")
    val roomVersion = "2.8.5"
    //noinspection UseTomlInstead
    implementation("androidx.room:room-runtime:$roomVersion")
    //noinspection UseTomlInstead
    annotationProcessor("androidx.room:room-compiler:$roomVersion")
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}