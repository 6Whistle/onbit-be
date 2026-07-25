plugins {
    id("onbit.spring-boot-application")
}

dependencies {
    implementation(project(":domain:identity"))
    implementation(project(":domain:community"))
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:chat"))
    implementation(project(":data:platform-data"))
    implementation(project(":infra:redis"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-websocket")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
