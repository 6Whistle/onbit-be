plugins {
    id("onbit.java-library")
}

dependencies {
    api(project(":data:core"))
    implementation(project(":domain:identity"))
    implementation(project(":domain:community"))
    implementation(project(":domain:broadcast"))
    implementation(project(":domain:chat"))
}
