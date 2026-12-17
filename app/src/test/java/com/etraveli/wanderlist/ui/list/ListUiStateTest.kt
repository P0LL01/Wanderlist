package com.etraveli.wanderlist.ui.list

import com.etraveli.wanderlist.model.Destination
import com.etraveli.wanderlist.model.sampleDestinations
import org.junit.Assert.assertEquals
import org.junit.Test

/** `visibleDestinations` is where search and "Favourites only" meet: a good place for fast tests. */
class ListUiStateTest {

    private val all = ListUiState(destinations = sampleDestinations)

    private fun ListUiState.visibleIso2() = visibleDestinations.map { it.iso2 }

    @Test
    fun `given no query, when listing the destinations, then everything is visible`() {
        // When
        val visible = all.visibleDestinations

        // Then
        assertEquals(sampleDestinations.size, visible.size)
    }

    @Test
    fun `given a query in odd upper and lower case, when listing, then the case is ignored`() {
        // TODO 2c: all.copy(query = "gREEc") must show only Greece. Use the helper visibleIso2() and compare with listOf("GR").
        //
        // Given
        val newQuery = all.copy(query = "gREEc")
        // When
        val visible = newQuery.visibleIso2()
        // Then
        assertEquals(listOf("GR"), visible)
    }

    @Test
    fun `given a query with spaces around it, when listing, then the query is trimmed`() {
        // TODO 2c: "  Greece " (spaces around it) must still find Greece.
        //
        // Given
        val newQuery = all.copy(query = "  Greece ")
        // When
        val visible = newQuery.visibleIso2()
        // Then
        assertEquals(listOf("GR"), visible)

    }

    @Test
    fun `given a query that matches nothing, when listing, then the list is empty`() {
        // TODO 2c: "Atlantis" is not in the list: the result is an empty list.
        //
        // Given
        val newQuery = all.copy(query = "Atlantis")
        // When
        val visible = newQuery.visibleIso2()
        // Then
        assertEquals(emptyList<String>(), visible)
    }

    @Test
    fun `given favourites only, when listing, then only the favourites are visible in list order`() {
        // TODO 2c: favouritesOnly = true and favourites = setOf("JP", "PT"): only those two are visible.
        // In which order? Run the test and see. Is that order what the user wants?
        //
        // Given
        val newQuery = all.copy(
            favouritesOnly = true,
            favourites = setOf("JP", "PT"),
        )
        // When
        val visible = newQuery.visibleIso2()
        // Then
        assertEquals(listOf("JP", "PT"), visible)
    }

    @Test
    fun `given a query and favourites only, when listing, then both filters apply`() {
        // TODO 2c: query "o" + favouritesOnly + favourites PT, SE, JP. Which countries contain an "o"?
        // Work out the expected result BEFORE you run the test.
        //
        // Given
        val newQuery = all.copy(
            query = "o",
            favouritesOnly = true,
            favourites = setOf("PT", "SE", "JP")
        )
        // When
        val visible = newQuery.visibleIso2()
        // Then
        assertEquals(listOf("PT"), visible)
    }
}
