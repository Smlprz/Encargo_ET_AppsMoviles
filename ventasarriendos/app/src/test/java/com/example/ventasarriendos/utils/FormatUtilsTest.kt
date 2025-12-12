package com.example.ventasarriendos.utils

import org.junit.Test
import org.junit.Assert.*

class FormatUtilsTest {

    @Test
    fun formatToCLP_formatsCorrectly() {
        val result = formatToCLP(9990.0)
        assertEquals("$9.990", result)
    }

    @Test
    fun formatToCLP_formatsZero() {
        val result = formatToCLP(0.0)
        assertEquals("$0", result)
    }

    @Test
    fun formatToCLP_formatsLargeNumber() {
        val result = formatToCLP(1000000.0)
        assertEquals("$1.000.000", result)
    }
}