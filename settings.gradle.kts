rootProject.name = "onbit"

include(
    ":common:core",
    ":context:shared-kernel",
    ":context:identity",
    ":context:community",
    ":context:broadcast",
    ":context:streaming",
    ":context:chat",
    ":data:data-rdb",
    ":data:data-redis",
    ":query:platform",
    ":query:admin",
    ":infra:aws",
    ":infra:ffmpeg",
    ":boot:platform",
    ":boot:streaming",
    ":boot:admin",
    ":boot:batch",
)
