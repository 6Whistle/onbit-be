pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "onbit"

include(
    ":common:core",
    ":domain:shared-kernel",
    ":domain:identity",
    ":domain:community",
    ":domain:broadcast",
    ":domain:streaming",
    ":domain:chat",
    ":data:core",
    ":data:platform-data",
    ":data:streaming-data",
    ":data:admin-data",
    ":data:batch-data",
    ":infra:aws",
    ":infra:redis",
    ":infra:ffmpeg",
    ":boot:platform",
    ":boot:streaming",
    ":boot:admin",
    ":boot:batch",
)

project(":common:core").projectDir = file("common/core")
project(":common").projectDir = file("common")
project(":domain:shared-kernel").projectDir = file("domain/shared-kernel")
project(":domain").projectDir = file("domain")
project(":domain:identity").projectDir = file("domain/identity")
project(":domain:community").projectDir = file("domain/community")
project(":domain:broadcast").projectDir = file("domain/broadcast")
project(":domain:streaming").projectDir = file("domain/streaming")
project(":domain:chat").projectDir = file("domain/chat")
project(":data:core").projectDir = file("data/core")
project(":data").projectDir = file("data")
project(":data:platform-data").projectDir = file("data/platform-data")
project(":data:streaming-data").projectDir = file("data/streaming-data")
project(":data:admin-data").projectDir = file("data/admin-data")
project(":data:batch-data").projectDir = file("data/batch-data")
project(":infra:aws").projectDir = file("infra/aws")
project(":infra").projectDir = file("infra")
project(":infra:redis").projectDir = file("infra/redis")
project(":infra:ffmpeg").projectDir = file("infra/ffmpeg")
project(":boot:platform").projectDir = file("boot/platform")
project(":boot").projectDir = file("boot")
project(":boot:streaming").projectDir = file("boot/streaming")
project(":boot:admin").projectDir = file("boot/admin")
project(":boot:batch").projectDir = file("boot/batch")
