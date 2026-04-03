package com.focusshield.domain.model

data class SurgicalFilter(
    val packageName: String,
    val appName: String,
    val blockedElements: List<InAppElement>
)

data class InAppElement(
    val id: String,
    val displayName: String,
    val description: String,
    val elementType: ElementType
)

enum class ElementType {
    TAB,
    SCREEN,
    BUTTON,
    FEED
}

object SurgicalFilters {
    val predefinedFilters = listOf(
        SurgicalFilter(
            packageName = "com.instagram.android",
            appName = "Instagram",
            blockedElements = listOf(
                InAppElement(
                    id = "instagram_reels",
                    displayName = "Reels",
                    description = "Block the Reels tab and feed",
                    elementType = ElementType.TAB
                ),
                InAppElement(
                    id = "instagram_explore",
                    displayName = "Explore",
                    description = "Block the Explore page (infinite scroll)",
                    elementType = ElementType.TAB
                ),
                InAppElement(
                    id = "instagram_home_feed",
                    displayName = "Home Feed",
                    description = "Block home feed scrolling",
                    elementType = ElementType.FEED
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.google.android.youtube",
            appName = "YouTube",
            blockedElements = listOf(
                InAppElement(
                    id = "youtube_shorts",
                    displayName = "Shorts",
                    description = "Block YouTube Shorts",
                    elementType = ElementType.TAB
                ),
                InAppElement(
                    id = "youtube_home",
                    displayName = "Home Feed",
                    description = "Block home recommendation feed",
                    elementType = ElementType.FEED
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.tiktok",
            appName = "TikTok",
            blockedElements = listOf(
                InAppElement(
                    id = "tiktok_for_you",
                    displayName = "For You Page",
                    description = "Block the main FYP",
                    elementType = ElementType.SCREEN
                ),
                InAppElement(
                    id = "tiktok_following",
                    displayName = "Following",
                    description = "Block following feed",
                    elementType = ElementType.SCREEN
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.twitter.android",
            appName = "Twitter/X",
            blockedElements = listOf(
                InAppElement(
                    id = "twitter_home",
                    displayName = "Home Timeline",
                    description = "Block home timeline",
                    elementType = ElementType.FEED
                ),
                InAppElement(
                    id = "twitter_explore",
                    displayName = "Explore",
                    description = "Block explore/trending",
                    elementType = ElementType.TAB
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.facebook.katana",
            appName = "Facebook",
            blockedElements = listOf(
                InAppElement(
                    id = "facebook_feed",
                    displayName = "News Feed",
                    description = "Block news feed",
                    elementType = ElementType.FEED
                ),
                InAppElement(
                    id = "facebook_watch",
                    displayName = "Watch",
                    description = "Block video feed",
                    elementType = ElementType.TAB
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.snapchat.android",
            appName = "Snapchat",
            blockedElements = listOf(
                InAppElement(
                    id = "snapchat_discover",
                    displayName = "Discover",
                    description = "Block discover content",
                    elementType = ElementType.TAB
                ),
                InAppElement(
                    id = "snapchat_map",
                    displayName = "Snap Map",
                    description = "Block snap map",
                    elementType = ElementType.SCREEN
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.zhiliaoapp.musically",
            appName = "TikTok (Alternate)",
            blockedElements = listOf(
                InAppElement(
                    id = "musically_for_you",
                    displayName = "For You",
                    description = "Block FYP",
                    elementType = ElementType.SCREEN
                )
            )
        ),
        SurgicalFilter(
            packageName = "com.reddit.frontpage",
            appName = "Reddit",
            blockedElements = listOf(
                InAppElement(
                    id = "reddit_home",
                    displayName = "Home Feed",
                    description = "Block home feed",
                    elementType = ElementType.FEED
                ),
                InAppElement(
                    id = "reddit_popular",
                    displayName = "Popular",
                    description = "Block popular feed",
                    elementType = ElementType.TAB
                )
            )
        )
    )
    
    fun getFilterForPackage(packageName: String): SurgicalFilter? {
        return predefinedFilters.find { it.packageName == packageName }
    }
    
    fun isSurgicalApp(packageName: String): Boolean {
        return predefinedFilters.any { it.packageName == packageName }
    }
}