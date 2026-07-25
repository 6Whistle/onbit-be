dependencies {
    implementation(project(":context:identity"))
    implementation(project(":context:community"))
    implementation(project(":context:broadcast"))
    implementation(project(":context:chat"))
    implementation(project(":query:admin"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    runtimeOnly(project(":data:data-rdb"))

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
