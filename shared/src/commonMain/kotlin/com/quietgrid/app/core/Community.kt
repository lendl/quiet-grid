package com.quietgrid.app.core

import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.community_ask_difficulty
import org.jetbrains.compose.resources.StringResource

data class CommunityAsk(val questionRes: StringResource, val url: String)

val COMMUNITY_ASK: CommunityAsk? = CommunityAsk(
    questionRes = Res.string.community_ask_difficulty,
    url = "$DISCUSSIONS_URL/82",
)
