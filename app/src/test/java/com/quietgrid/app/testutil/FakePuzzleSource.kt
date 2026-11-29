package com.quietgrid.app.testutil

import com.quietgrid.app.core.Difficulty

open class FakePuzzleSource<E>(
    random: List<E?> = emptyList(),
    private val byId: Map<Pair<Difficulty, String>, E> = emptyMap(),
) {
    private val queue = ArrayDeque(random)
    private val pool = random.filterNotNull()

    protected fun nextRandom(): E? = if (queue.size > 1) queue.removeFirst() else queue.firstOrNull()

    protected fun pool(): List<E> = pool

    protected fun lookup(difficulty: Difficulty, id: String): E? = byId[difficulty to id]
}
