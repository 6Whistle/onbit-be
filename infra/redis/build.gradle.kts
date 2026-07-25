plugins {
    id("onbit.java-library")
}

dependencies {
    implementation(project(":domain:identity"))
    implementation(project(":domain:chat"))
}
