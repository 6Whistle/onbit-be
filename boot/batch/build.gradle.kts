plugins {
    id("onbit.spring-boot-application")
}

dependencies {
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:streaming"))
    implementation(project(":data:batch-data"))
    implementation(project(":infra:aws"))
    implementation("org.springframework.boot:spring-boot-starter")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
