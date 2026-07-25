dependencies {
    implementation(project(":domain:identity"))
    implementation(project(":domain:community"))
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:chat"))
    implementation(project(":data:data-admin"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
