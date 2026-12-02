package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.data.mapper.toDomain
import com.ribollitiago.tvshows.data.remote.ImageDto
import com.ribollitiago.tvshows.data.remote.RatingDto
import com.ribollitiago.tvshows.data.remote.ShowDto
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class ShowMapperTest {

    @Test
    fun `toDomain maps all fields when dto is complete`(){
        val dto = ShowDto(
            id = 1,
            name =  "Breaking Bad",
            genres = listOf("Drama", "Crime"),
            image = ImageDto(medium = "https://img.test/medium.jgp", original = "https://img.test/orig.jpg"),
            rating = RatingDto(average = 9.5),
            summary = "<p>A chemistry teacher...</p>",
            url = "https://www.tvmaze.com/shows/169/breaking-bad"
        )

        val result = dto.toDomain()

        assertEquals(1, result.id)
        assertEquals("Breaking Bad", result.name)
        assertEquals(listOf("Drama", "Crime"), result.genres)
        assertEquals("https://img.test/medium.jgp", result.imageUrl)
        assertEquals(9.5, result.rating)
        assertEquals("<p>A chemistry teacher...</p>", result.summary)
        assertEquals("https://www.tvmaze.com/shows/169/breaking-bad", result.url)
    }

    @Test
    fun `toDomain maps nullable field as null when image, rating and summary are null`(){
        val dto = ShowDto(
            id = 2,
            name = "Unknown Show",
            genres = emptyList(),
            image = null,
            rating = null,
            summary = null,
            url = null
        )

        val result = dto.toDomain()

        assertEquals(2, result.id)
        assertEquals("Unknown Show", result.name)
        assertEquals(emptyList<String>(), result.genres)
        assertNull(result.imageUrl)
        assertNull(result.rating)
        assertNull(result.summary)
        assertNull(result.url)
    }
}