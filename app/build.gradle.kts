import java.io.File
import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.gesturex"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gesturex"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.2.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-service:2.8.7")

    implementation("com.google.mediapipe:tasks-vision:0.10.14")

    val cameraXVersion = "1.4.1"
    implementation("androidx.camera:camera-core:$cameraXVersion")
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")

    debugImplementation("androidx.compose.ui:ui-tooling")
}



val handLandmarkerModel = layout.projectDirectory.file("src/main/assets/hand_landmarker.task")
val downloadHandLandmarkerModel by tasks.registering {
    outputs.file(handLandmarkerModel)
    doLast {
        val modelFile = handLandmarkerModel.asFile
        if (!modelFile.exists() || MessageDigest.getInstance("SHA-256")
                .digest(modelFile.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) } !=
                "fbc2a30080c3c557093b5ddfc334698132eb341044ccee322ccf8bcf3607cde1") {
            modelFile.parentFile.mkdirs()
            val temporaryFile = File(modelFile.parentFile, "hand_landmarker.task.download")
            URL("https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task")
                .openStream().use { input -> temporaryFile.outputStream().use { output -> input.copyTo(output) } }
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(temporaryFile.readBytes()).joinToString("") { "%02x".format(it.toInt() and 0xff) }
            check(digest == "fbc2a30080c3c557093b5ddfc334698132eb341044ccee322ccf8bcf3607cde1") {
                "Downloaded hand model failed SHA-256 verification"
            }
            check(temporaryFile.renameTo(modelFile)) { "Could not move verified hand model into assets" }
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(downloadHandLandmarkerModel)
}
