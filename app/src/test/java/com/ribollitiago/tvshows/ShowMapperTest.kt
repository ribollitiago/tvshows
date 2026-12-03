package com.ribollitiago.tvshows

import com.ribollitiago.tvshows.data.mapper.toDomain
import com.ribollitiago.tvshows.data.remote.CrewDto
import com.ribollitiago.tvshows.data.remote.EmbeddedDto
import com.ribollitiago.tvshows.data.remote.ImageDto
import com.ribollitiago.tvshows.data.remote.PersonDto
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
            url = "https://www.tvmaze.com/shows/169/breaking-bad",
            premiered = "2008-01-20",
            embedded = EmbeddedDto(
                crew = listOf(
                    CrewDto(type = "Producer", person = PersonDto(name = "Alguem")),
                    CrewDto(type = "Creator", person = PersonDto(name = "Vince Gilligan"))
                )
            )
        )

        val result = dto.toDomain()

        assertEquals(1, result.id)
        assertEquals("Breaking Bad", result.name)
        assertEquals(listOf("Drama", "Crime"), result.genres)
        assertEquals("https://img.test/medium.jgp", result.imageMediumUrl)
        assertEquals("https://img.test/orig.jpg", result.imageOriginalUrl)
        assertEquals(9.5, result.rating)
        assertEquals("<p>A chemistry teacher...</p>", result.summary)
        assertEquals("https://www.tvmaze.com/shows/169/breaking-bad", result.url)
        assertEquals("2008-01-20", result.premiered)
        assertEquals("Vince Gilligan", result.creator)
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
            url = null,
            premiered = null,
            embedded = null
        )

        val result = dto.toDomain()

        assertEquals(2, result.id)
        assertEquals("Unknown Show", result.name)
        assertEquals(emptyList<String>(), result.genres)
        assertNull(result.imageMediumUrl)
        assertNull(result.imageOriginalUrl)
        assertNull(result.rating)
        assertNull(result.summary)
        assertNull(result.url)
        assertNull(result.premiered)
        assertNull(result.creator)
    }

    @Test
    fun `toDomain maps creator as null when crew has no Creator`(){
        val dto = ShowDto(
            id = 3,
            name = "Sem criador",
            embedded = EmbeddedDto(
                crew = listOf(CrewDto(type = "Producer", person = PersonDto(name = "Alguem")))
            )
        )

        assertNull(dto.toDomain().creator)
    }
}