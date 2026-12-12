plugins {
    alias(libs.plugins.android.application)
    jacoco
}

android {
    namespace = "com.example.wordcounter"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.wordcounter"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.viewmodel)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.test.core)
    androidTestImplementation(libs.test.core)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.withType<Test>().configureEach {
    // Robolectric loads app classes in its own class loader on the local JVM.
    extensions.configure<JacocoTaskExtension> {
        sessionId = "WordCounter-local-tests"
        isIncludeNoLocationClasses = true
        includes = listOf("com.example.wordcounter.*")
    }
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    jvmArgs(
        "--enable-native-access=ALL-UNNAMED",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-opens=java.base/java.io=ALL-UNNAMED",
        "--add-opens=java.base/java.net=ALL-UNNAMED",
        "--add-opens=java.base/java.security=ALL-UNNAMED",
        "--add-opens=java.base/java.text=ALL-UNNAMED",
        "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
        "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
        "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED"
    )
}

// Use the app compiler's output. This includes MainActivity and its callbacks,
// but not Android libraries, test classes or the separately generated R class.
fun JacocoReportBase.useDebugUnitTests() {
    val tests = tasks.named<Test>("testDebugUnitTest")
    dependsOn(tests)
    executionData(tests.get())
    classDirectories.from(tasks.named<JavaCompile>("compileDebugJavaWithJavac").flatMap { it.destinationDirectory })
    sourceDirectories.from(layout.projectDirectory.dir("src/main/java"))
}

val coverageReport = tasks.register<JacocoReport>("wordCounterCoverage") {
    group = "verification"
    description = "Run local tests and write HTML and XML coverage reports."
    useDebugUnitTests()
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("verifyWordCounterCoverage") {
    group = "verification"
    description = "Fail if any application class or method was missed by the local tests."
    dependsOn(coverageReport)
    useDebugUnitTests()
    violationRules {
        rule {
            for (metric in listOf("CLASS", "METHOD")) {
                // An empty report must not count as complete coverage.
                limit {
                    counter = metric
                    value = "TOTALCOUNT"
                    minimum = 1.toBigDecimal()
                }
                limit {
                    counter = metric
                    value = "MISSEDCOUNT"
                    maximum = 0.toBigDecimal()
                }
            }
        }
    }
}
