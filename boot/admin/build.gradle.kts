plugins {
    id("onbit.spring-boot-application")
}

dependencies {
    implementation(project(":domain:identity"))
    implementation(project(":domain:community"))
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:chat"))
    implementation(project(":data:admin-data"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
