dependencies {
    implementation(project(":context:identity"))
    implementation(project(":context:community"))
    implementation(project(":context:broadcast"))
    implementation(project(":context:chat"))
    implementation(project(":query:platform"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-websocket")

    runtimeOnly(project(":data:data-rdb"))
    runtimeOnly(project(":data:data-redis"))

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("com.h2database:h2")
}
