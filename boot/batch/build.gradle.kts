dependencies {
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:streaming"))
    implementation(project(":data:data-batch"))
    implementation(project(":infra:aws"))
    implementation("org.springframework.boot:spring-boot-starter")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
