package com.example

import com.example.engine.ChessEngine
import com.example.model.AccessoryStyle
import com.example.model.AvatarGender
import com.example.model.HairStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarAndOfflineBotTest {
    @Test
    fun hairStylesAreStrictlyFilteredByGender() {
        val male = HairStyle.forGender(AvatarGender.MALE)
        val female = HairStyle.forGender(AvatarGender.FEMALE)

        assertEquals(10, male.size)
        assertEquals(10, female.size)
        assertTrue(male.all { it.gender == AvatarGender.MALE })
        assertTrue(female.all { it.gender == AvatarGender.FEMALE })
        assertTrue(male.intersect(female.toSet()).isEmpty())
        assertEquals(HairStyle.entries.size, male.size + female.size)
    }

    @Test
    fun accessoriesFilterGenderItemsAndIncludeRoundGlasses() {
        val maleAcc = AccessoryStyle.forGender(AvatarGender.MALE)
        val femaleAcc = AccessoryStyle.forGender(AvatarGender.FEMALE)

        assertTrue(AccessoryStyle.ROUND_GLASSES in maleAcc)
        assertTrue(AccessoryStyle.ROUND_GLASSES in femaleAcc)
        assertTrue(AccessoryStyle.TIE in maleAcc)
        assertFalse(AccessoryStyle.TIE in femaleAcc)
        assertTrue(AccessoryStyle.BOW in femaleAcc)
        assertFalse(AccessoryStyle.BOW in maleAcc)
        assertTrue(AccessoryStyle.EARRINGS in femaleAcc)
        assertFalse(AccessoryStyle.EARRINGS in maleAcc)
        assertTrue(AccessoryStyle.HEADBAND in femaleAcc)
        assertFalse(AccessoryStyle.HEADBAND in maleAcc)
    }

    @Test
    fun offlineTrainedBotProducesLegalMovesAcrossEloRange() {
        val start = ChessEngine.initialState()
        val legal = ChessEngine.generateLegalMoves(start)
        listOf(1, 500, 900, 1500, 2500).forEach { elo ->
            val move = ChessEngine.pickOfflineTrainedMove(start, elo)
            assertNotNull("Expected a legal offline bot move for Elo $elo", move)
            assertTrue(legal.any { it.from == move!!.from && it.to == move.to })
        }
    }
}
