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

        assertEquals(14, male.size)
        assertEquals(14, female.size)
        assertTrue(male.all { it.gender == AvatarGender.MALE })
        assertTrue(female.all { it.gender == AvatarGender.FEMALE })
        assertTrue(male.intersect(female.toSet()).isEmpty())
        assertEquals(HairStyle.entries.size, male.size + female.size)
        assertTrue(HairStyle.UNDERCUT in male)
        assertTrue(HairStyle.MAN_BUN in male)
        assertTrue(HairStyle.HALF_UP in female)
        assertTrue(HairStyle.LOB in female)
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
        assertTrue(AccessoryStyle.CHOKER in femaleAcc)
        assertFalse(AccessoryStyle.CHOKER in maleAcc)
        assertTrue(AccessoryStyle.HAIRPIN in femaleAcc)
        assertFalse(AccessoryStyle.HAIRPIN in maleAcc)
        assertTrue(AccessoryStyle.BEARD in maleAcc)
        assertFalse(AccessoryStyle.BEARD in femaleAcc)
        assertTrue(AccessoryStyle.MUSTACHE in maleAcc)
        assertFalse(AccessoryStyle.MUSTACHE in femaleAcc)
        assertTrue(AccessoryStyle.GOATEE in maleAcc)
        assertFalse(AccessoryStyle.GOATEE in femaleAcc)
        assertTrue(AccessoryStyle.BERET in maleAcc && AccessoryStyle.BERET in femaleAcc)
        assertTrue(AccessoryStyle.MONOCLE in maleAcc && AccessoryStyle.MONOCLE in femaleAcc)
        assertTrue(AccessoryStyle.EARBUDS in maleAcc && AccessoryStyle.EARBUDS in femaleAcc)
        assertTrue(AccessoryStyle.BUCKET_HAT in maleAcc && AccessoryStyle.BUCKET_HAT in femaleAcc)
        assertTrue(AccessoryStyle.BANDANA in maleAcc && AccessoryStyle.BANDANA in femaleAcc)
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
