plugins {
    id("onbit.java-library")
}

dependencies {
    api(project(":data:core"))
    implementation(project(":domain:streaming"))
}
