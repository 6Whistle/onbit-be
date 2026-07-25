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
