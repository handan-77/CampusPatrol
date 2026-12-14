package com.campus.patrol.util

import com.campus.patrol.model.TrackPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {
    @Test
    fun `buildCsv writes header and rows`() {
        val points = listOf(
            TrackPoint(id = 1, trackId = 100, lat = 28.22, lng = 112.94, timestamp = 1000L),
            TrackPoint(id = 2, trackId = 100, lat = 28.23, lng = 112.95, timestamp = 2000L),
        )
        val csv = CsvExporter.buildCsv(points)
        val lines = csv.trim().split("\n")
        assertEquals("timestamp,lat,lng", lines[0])
        assertEquals(3, lines.size)
        assertEquals("1000,28.22,112.94", lines[1])
        assertEquals("2000,28.23,112.95", lines[2])
    }

    @Test
    fun `buildCsv empty only header`() {
        assertEquals("timestamp,lat,lng\n", CsvExporter.buildCsv(emptyList()))
        assertTrue(CsvExporter.buildCsv(emptyList()).endsWith("\n"))
    }
}
