package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.session.ChallengerConfig
import com.quietgrid.app.session.ChallengerSession

val CRYPTARITHM_CHALLENGER_CONFIG = ChallengerConfig(
    startingSeconds = 150.0,
    bonusSeconds = 30.0,
    solvesPerTier = 3,
    startingLives = 3,
)

typealias CryptarithmChallengerSession = ChallengerSession<CryptarithmSession>
