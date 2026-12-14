package com.quietgrid.engine.animaldoku

fun assignRegionColors(
    regions: List<List<Int>>,
    paletteSize: Int,
    forbiddenPairs: Set<Pair<Int, Int>>,
): List<Int> {
    val regionCount = (regions.flatten().maxOrNull() ?: -1) + 1
    val indexColors = List(regionCount) { it % paletteSize }
    if (regionCount == 0) return indexColors

    val neighbors = regionNeighbors(regions, regionCount)
    val forbidden = forbiddenPairs.map { (a, b) -> minOf(a, b) to maxOf(a, b) }.toSet()
    fun clashes(colorA: Int, colorB: Int): Boolean = (minOf(colorA, colorB) to maxOf(colorA, colorB)) in forbidden
    if (regionCount > paletteSize) {
        return reuseColorsAcrossDistantRegions(neighbors, paletteSize, ::clashes)
            ?: reuseColorsAcrossDistantRegions(neighbors, paletteSize) { _, _ -> false }
            ?: indexColors
    }
    val neighborIndices = neighbors.map { it.toIntArray() }
    val clashTable = Array(paletteSize) { colorA -> BooleanArray(paletteSize) { colorB -> clashes(colorA, colorB) } }
    val candidateOrders = List(regionCount) { region ->
        (listOf(region % paletteSize) + (0 until paletteSize).filter { it != region % paletteSize }).toIntArray()
    }

    val colors = IntArray(regionCount) { -1 }
    val used = BooleanArray(paletteSize)

    fun addedClashes(region: Int, color: Int): Int {
        var count = 0
        for (neighbor in neighborIndices[region]) {
            val neighborColor = colors[neighbor]
            if (neighborColor >= 0 && clashTable[color][neighborColor]) count++
        }
        return count
    }

    fun assignWithoutClashes(region: Int): Boolean {
        if (region == regionCount) return true
        for (color in candidateOrders[region]) {
            if (used[color] || addedClashes(region, color) > 0) continue
            colors[region] = color
            used[color] = true
            if (assignWithoutClashes(region + 1)) return true
            colors[region] = -1
            used[color] = false
        }
        return false
    }

    if (assignWithoutClashes(0)) return colors.toList()

    var best = indexColors
    var bestClashes = Int.MAX_VALUE

    fun searchFewestClashes(region: Int, clashesSoFar: Int) {
        if (clashesSoFar >= bestClashes) return
        if (region == regionCount) {
            best = colors.toList()
            bestClashes = clashesSoFar
            return
        }
        for (color in candidateOrders[region]) {
            if (used[color]) continue
            val added = addedClashes(region, color)
            colors[region] = color
            used[color] = true
            searchFewestClashes(region + 1, clashesSoFar + added)
            colors[region] = -1
            used[color] = false
        }
    }

    searchFewestClashes(0, 0)
    return best
}

private fun reuseColorsAcrossDistantRegions(
    neighbors: List<Set<Int>>,
    paletteSize: Int,
    clashes: (Int, Int) -> Boolean,
): List<Int>? {
    val colors = IntArray(neighbors.size) { -1 }
    val usage = IntArray(paletteSize)

    fun assign(region: Int): Boolean {
        if (region == neighbors.size) return true
        val taken = neighbors[region].mapNotNull { colors[it].takeIf { color -> color >= 0 } }.toSet()
        val order = (0 until paletteSize)
            .filter { color -> color !in taken && taken.none { clashes(color, it) } }
            .sortedWith(compareBy({ usage[it] }, { it }))
        for (color in order) {
            colors[region] = color
            usage[color]++
            if (assign(region + 1)) return true
            usage[color]--
            colors[region] = -1
        }
        return false
    }

    return if (assign(0)) colors.toList() else null
}

private fun regionNeighbors(regions: List<List<Int>>, regionCount: Int): List<Set<Int>> {
    val neighbors = List(regionCount) { mutableSetOf<Int>() }
    for (row in regions.indices) {
        for (col in regions[row].indices) {
            val region = regions[row][col]
            val below = regions.getOrNull(row + 1)?.getOrNull(col)
            val right = regions[row].getOrNull(col + 1)
            for (other in listOfNotNull(below, right)) {
                if (other != region) {
                    neighbors[region] += other
                    neighbors[other] += region
                }
            }
        }
    }
    return neighbors
}
