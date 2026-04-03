package com.focusshield.domain.model

enum class SessionTemplate(
    val displayName: String,
    val defaultDurationMinutes: Int,
    val description: String,
    val suggestedApps: List<String> = emptyList()
) {
    WORK(
        displayName = "Work Focus",
        defaultDurationMinutes = 90,
        description = "Deep work session without distractions",
        suggestedApps = listOf(
            "com.instagram.android",
            "com.twitter.android",
            "com.facebook.katana",
            "com.snapchat.android",
            "com.tiktok",
            "com.zhiliaoapp.musically"
        )
    ),
    STUDY(
        displayName = "Study Session",
        defaultDurationMinutes = 45,
        description = "Concentrated study time",
        suggestedApps = listOf(
            "com.instagram.android",
            "com.twitter.android",
            "com.snapchat.android",
            "com.tiktok"
        )
    ),
    PRE_SLEEP(
        displayName = "Pre-Sleep",
        defaultDurationMinutes = 30,
        description = "Wind down before bed",
        suggestedApps = listOf(
            "com.instagram.android",
            "com.twitter.android",
            "com.facebook.katana",
            "com.snapchat.android",
            "com.tiktok",
            "com.zhiliaoapp.musically",
            "com.google.android.youtube"
        )
    ),
    POMODORO(
        displayName = "Pomodoro",
        defaultDurationMinutes = 25,
        description = "Classic 25-minute focus",
        suggestedApps = listOf(
            "com.instagram.android",
            "com.twitter.android"
        )
    ),
    DIGITAL_DETOX(
        displayName = "Digital Detox",
        defaultDurationMinutes = 120,
        description = "Extended break from social media",
        suggestedApps = listOf(
            "com.instagram.android",
            "com.twitter.android",
            "com.facebook.katana",
            "com.snapchat.android",
            "com.tiktok",
            "com.zhiliaoapp.musically",
            "com.google.android.youtube"
        )
    );
    
    companion object {
        fun fromName(name: String): SessionTemplate? {
            return entries.find { it.name == name }
        }
    }
}