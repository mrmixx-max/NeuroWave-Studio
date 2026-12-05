package com.example

import com.example.widget.WidgetLayoutMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLayoutMathTest {

    @Test
    fun zellenFolgenDerZellgeometrie() {
        assertEquals(1, WidgetLayoutMath.cellsFor(40))
        assertEquals(2, WidgetLayoutMath.cellsFor(110))
        assertEquals(3, WidgetLayoutMath.cellsFor(180))
    }

    @Test
    fun zellenSindNachObenUndUntenBegrenzt() {
        assertEquals(3, WidgetLayoutMath.cellsFor(250))
        assertEquals(1, WidgetLayoutMath.cellsFor(0))
    }

    @Test
    fun breiteWidgetsStehenNebeneinander() {
        assertTrue(WidgetLayoutMath.isWide(180, 40))
        assertTrue(WidgetLayoutMath.isWide(110, 110))
        assertFalse(WidgetLayoutMath.isWide(40, 180))
    }

    @Test
    fun sitzungszahlFolgtDerHauptachse() {
        assertEquals(1, WidgetLayoutMath.slotsFor(40, 40))
        assertEquals(2, WidgetLayoutMath.slotsFor(110, 40))
        assertEquals(3, WidgetLayoutMath.slotsFor(180, 40))
        assertEquals(2, WidgetLayoutMath.slotsFor(40, 110))
        assertEquals(3, WidgetLayoutMath.slotsFor(40, 180))
    }
}
