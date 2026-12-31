package com.silah.app

import org.junit.Assert.*
import org.junit.Test

class CityCatalogTest {
    private val cairo = City("Cairo", "Cairo", "القاهرة", 30.0444, 31.2357, "EG", "Africa/Cairo")
    private val alexandria = City("Alexandria", "Alexandria", "الإسكندرية", 31.2, 29.92, "EG", "Africa/Cairo")

    @Test fun searchIgnoresArabicDiacriticsAndHamza() {
        assertEquals(listOf(cairo), CityCatalog.search(listOf(cairo, alexandria), "القَاهِرَة"))
        assertEquals(listOf(alexandria), CityCatalog.search(listOf(cairo, alexandria), "الاسكندرية"))
    }

    @Test fun shortQueriesDoNotReturnAllCities() {
        assertTrue(CityCatalog.search(listOf(cairo), "ق").isEmpty())
    }

    @Test fun nearestReturnsOnlyNearbyCities() {
        assertEquals(cairo, CityCatalog.nearest(listOf(cairo, alexandria), 30.05, 31.24))
        assertNull(CityCatalog.nearest(listOf(cairo, alexandria), 40.71, -74.01))
        assertNull(CityCatalog.nearest(emptyList(), 30.05, 31.24))
    }
}
