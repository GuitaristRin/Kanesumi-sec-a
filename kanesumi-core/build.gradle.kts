plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "io.github.takahashirinta.kanesumi.core"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }
    // 设计 token 与控件底纹的真源在 Kanesumi-assets（子模块），这里直接编生成物，零拷贝。
    sourceSets {
        getByName("main") {
            java.srcDir(rootProject.file("third_party/kanesumi-assets/kotlin"))
            java.srcDir(rootProject.file("third_party/kanesumi-assets/generated/kotlin"))
        }
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)
}
