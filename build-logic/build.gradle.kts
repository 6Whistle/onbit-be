plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
}

group = "com.onbit.buildlogic"

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(libs.spring.boot.gradle.plugin)

    testImplementation(platform(libs.spring.boot.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    plugins {
        create("javaLibrary") {
            id = "onbit.java-library"
            implementationClass = "com.onbit.buildlogic.JavaLibraryConventionPlugin"
        }
        create("springBootApplication") {
            id = "onbit.spring-boot-application"
            implementationClass = "com.onbit.buildlogic.SpringBootApplicationConventionPlugin"
        }
        create("moduleBoundaries") {
            id = "onbit.module-boundaries"
            implementationClass = "com.onbit.buildlogic.ModuleBoundariesPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
