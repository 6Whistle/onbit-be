rootProject.name = "onbit"

include(
    ":common:core",
    ":domain:shared-kernel",
    ":domain:identity",
    ":domain:community",
    ":domain:broadcast",
    ":domain:streaming",
    ":domain:chat",
    ":data:data-rdb",
    ":data:data-redis",
    ":data:data-platform",
    ":data:data-streaming",
    ":data:data-admin",
    ":data:data-batch",
    ":infra:aws",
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
project(":data:data-rdb").projectDir = file("data/data-rdb")
project(":data:data-redis").projectDir = file("data/data-redis")
project(":data").projectDir = file("data")
project(":data:data-platform").projectDir = file("data/data-platform")
project(":data:data-streaming").projectDir = file("data/data-streaming")
project(":data:data-admin").projectDir = file("data/data-admin")
project(":data:data-batch").projectDir = file("data/data-batch")
project(":infra:aws").projectDir = file("infra/aws")
project(":infra").projectDir = file("infra")
project(":infra:ffmpeg").projectDir = file("infra/ffmpeg")
project(":boot:platform").projectDir = file("boot/platform")
project(":boot").projectDir = file("boot")
project(":boot:streaming").projectDir = file("boot/streaming")
project(":boot:admin").projectDir = file("boot/admin")
project(":boot:batch").projectDir = file("boot/batch")
