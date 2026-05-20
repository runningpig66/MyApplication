import com.android.build.api.variant.BuildConfigField
import com.android.build.api.variant.ResValue
import com.android.build.api.variant.impl.VariantOutputImpl
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val versionPropsFile = rootProject.layout.projectDirectory.file("version.properties")
val versionProps = Properties()
providers.fileContents(versionPropsFile).asText.orNull?.let { fileContent ->
    versionProps.load(StringReader(fileContent))
}
val dynamicVersionCode = versionProps.getProperty("VERSION_CODE").toIntOrNull()
    ?: throw GradleException("Build aborted: VERSION_CODE is missing or not a valid integer in version.properties.")
val dynamicVersionName: String = versionProps.getProperty("VERSION_NAME")
    ?: throw GradleException("Build aborted: VERSION_NAME property is missing in version.properties.")

/*val keystoreProperties = Properties()
val localPropertiesFile = layout.projectDirectory.file("local.properties")
providers.fileContents(localPropertiesFile).asText.orNull?.let { fileContent ->
    keystoreProperties.load(StringReader(fileContent))
}*/

android {
    namespace = "com.example.myapplication"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = dynamicVersionCode
        versionName = dynamicVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    /*signingConfigs {
        create("release") {
            keyAlias = keystoreProperties.getProperty("ALIAS_NAME")
            keyPassword = keystoreProperties.getProperty("ALIAS_PASSWORD")
            storePassword = keystoreProperties.getProperty("KEY_PASSWORD")
            val keyPath = keystoreProperties.getProperty("KEY_PATH")
            if (keyPath != null) {
                storeFile = file(keyPath)
            }
        }
    }*/

    flavorDimensions += listOf("market")
    productFlavors {
        create("global") {
            dimension = "market"
        }
        create("china") {
            dimension = "market"
            applicationIdSuffix = ".cn"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled = false
        }
        /*create("internal") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".internal"
        }*/
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

androidComponents {
    onVariants { variant ->
        val isDebug = variant.buildType == "debug"
        val isChina = variant.flavorName == "china"
        val baseUrl = when {
            isChina && isDebug -> "\"https://test-api.china.cn\""
            isChina && !isDebug -> "\"https://api.china.cn\""
            !isChina && isDebug -> "\"https://test-api.global.com\""
            else -> "\"https://api.global.com\"" // global release
        }
        variant.buildConfigFields?.put(
            "BASE_URL",
            BuildConfigField("String", baseUrl, "接口地址")
        )
        val flavorMarketStr = if (isChina) "中国市场" else "全球市场"
        variant.resValues.put(
            variant.makeResValueKey("string", "flavor_market"),
            ResValue(flavorMarketStr, "市场渠道")
        )
        val envDescStr = when {
            isChina && isDebug -> "国内测试环境"
            isChina && !isDebug -> "国内生产环境"
            !isChina && isDebug -> "海外测试环境"
            else -> "海外生产环境"
        }
        variant.resValues.put(
            variant.makeResValueKey("string", "env_desc"),
            ResValue(envDescStr, "环境描述")
        )
        variant.outputs.forEach { output ->
            val out = output as VariantOutputImpl
            val isRelease = variant.buildType == "release"
            val timeSuffix = if (isRelease) "_" + SimpleDateFormat("MMdd_HHmm").format(Date()) else ""
            val newApkName = "Bookkeeping_v${dynamicVersionName}_${variant.name}${timeSuffix}.apk"
            out.outputFileName = newApkName
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(project(":library1"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

//    // 只有打 china 的包（不管是 debug 还是 release），才会引入支付宝
//    "chinaImplementation"("com.alipay.sdk:alipay-sdk-java:15.8.14")
//    // 只有打 global 的包，才会引入谷歌支付
//    "globalImplementation"("com.android.billingclient:billing:6.0.1")
//    // 只有打 debug 包时，才会引入卡顿检测或网络抓包工具 (LeakCanary / Chucker)
//    "debugImplementation"("com.squareup.leakcanary:leakcanary-android:2.14")
}

/*tasks.create("myClean1", Delete::class) {
    println(1)
    delete(layout.buildDirectory)
    println(layout.buildDirectory.get())
    println(2)

    // doLast方法用于向当前Task的动作队列尾部追加执行块。该操作遵循先进先出机制，代码块的执行顺序与编写顺序保持强一致性。
    // 其调用时机严格位于任务底层核心逻辑完成之后，适用于处理构建产物校验、后续状态流转通知或最终结果输出。
    doLast {
        println(3)
    }
    // doFirst方法用于在任务进入执行阶段时，向当前Task的动作队列头部注册执行块。该操作遵循后进先出机制，即较晚声明的代码块将在执行阶段被优先触发。
    // 其调用时机严格位于任务底层核心逻辑执行之前，适用于处理前置环境校验、参数预处理或拦截器逻辑。
    doFirst {
        println(4)
    }
    doLast {
        println(5)
    }
    doFirst {
        println(6)
    }
}*/

/*tasks.register<Delete>("myClean2") {
    println(1)
    delete(layout.buildDirectory)
    println(layout.buildDirectory.get())
    println(2)
}*/
