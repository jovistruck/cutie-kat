package com.example.catgames

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger
import java.util.Locale

class CatDoublerStateTest {

    @Test
    fun initialState_hasOneCatAtFullSize() {
        val state = CatDoublerState()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)
        assertEquals("1", state.formattedCount(Locale.US))
    }

    @Test
    fun onCatTapped_doublesCatsAndHalvesSize() {
        var state = CatDoublerState()

        // 1st tap -> 2 cats, 128dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(2), state.catCount)
        assertEquals(128f, state.catSizeDp, 0.001f)

        // 2nd tap -> 4 cats, 64dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(4), state.catCount)
        assertEquals(64f, state.catSizeDp, 0.001f)

        // 3rd tap -> 8 cats, 32dp
        state = state.onCatTapped()
        assertEquals(BigInteger.valueOf(8), state.catCount)
        assertEquals(32f, state.catSizeDp, 0.001f)
    }

    @Test
    fun onCatDoubleTapped_dividesCatsByTwoAndDoublesSize() {
        var state = CatDoublerState()
        // Tap twice -> 4 cats at 64dp
        state = state.onCatTapped().onCatTapped()
        assertEquals(BigInteger.valueOf(4), state.catCount)
        assertEquals(64f, state.catSizeDp, 0.001f)

        // Double tap -> 2 cats at 128dp
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.valueOf(2), state.catCount)
        assertEquals(128f, state.catSizeDp, 0.001f)

        // Double tap again -> 1 cat at 256dp
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)

        // Double tap at 1 cat stays at 1 cat
        state = state.onCatDoubleTapped()
        assertEquals(BigInteger.ONE, state.catCount)
        assertEquals(256f, state.catSizeDp, 0.001f)
    }

    @Test
    fun formattedCount_usesCompactKMBTNotation() {
        assertEquals("999", CatDoublerState.formatCompactNumber(BigInteger.valueOf(999), Locale.US))
        assertEquals("1k", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_000), Locale.US))
        assertEquals("1.02k", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_024), Locale.US))
        assertEquals("1.04m", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_048_576), Locale.US))
        assertEquals("1.07b", CatDoublerState.formatCompactNumber(BigInteger.valueOf(1_073_741_824L), Locale.US))
    }

    @Test
    fun renderSizeDp_respectsMinimumFloorAfterManyTaps() {
        var state = CatDoublerState()
        repeat(10) {
            state = state.onCatTapped()
        }
        assertEquals(BigInteger.valueOf(1024), state.catCount)
        assertEquals(0.25f, state.catSizeDp, 0.0001f)
        assertEquals(CatDoublerState.MIN_RENDER_CAT_SIZE_DP, state.renderSizeDp, 0.0001f)
    }

    @Test
    fun petAction_hasTenTapBehaviorsAndEightCareAndToyActions() {
        assertEquals(10, PetAction.tapBehaviors.size)
        assertEquals(18, PetAction.entries.size)
    }
}
