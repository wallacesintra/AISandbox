package com.sintra.aisandbox

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform