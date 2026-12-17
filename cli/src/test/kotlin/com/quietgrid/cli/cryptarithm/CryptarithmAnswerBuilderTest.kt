package com.quietgrid.cli.cryptarithm

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertNotNull

class CryptarithmAnswerBuilderTest {
    @Test
    fun `a builder with one letter left gives every digit it hands out a letter`() {
        val builder = CryptarithmAnswerBuilder(maxLetters = 1, random = Random(4))
        val first = assertNotNull(builder.randomDigit())
        val second = assertNotNull(builder.randomDigit())
        assertNotNull(builder.letterFor(first))
        assertNotNull(builder.letterFor(second))
    }
}
