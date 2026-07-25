dependencies {
    implementation(project(":domain:streaming"))
    implementation(project(":data:data-streaming"))
    implementation(project(":infra:aws"))
    implementation(project(":infra:ffmpeg"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
