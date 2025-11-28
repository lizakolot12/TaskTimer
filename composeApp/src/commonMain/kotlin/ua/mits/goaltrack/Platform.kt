package ua.mits.goaltrack

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform