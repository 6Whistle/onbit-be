dependencies {
    implementation(project(":context:broadcast"))
    implementation(project(":context:streaming"))
    implementation("org.springframework.boot:spring-boot-starter")

    runtimeOnly(project(":data:data-rdb"))
    runtimeOnly(project(":data:data-redis"))
    runtimeOnly(project(":infra:aws"))

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
