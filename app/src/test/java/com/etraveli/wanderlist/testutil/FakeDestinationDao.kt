package com.etraveli.wanderlist.testutil

import com.etraveli.wanderlist.data.local.DestinationDao
import com.etraveli.wanderlist.data.local.DestinationEntity
import com.etraveli.wanderlist.data.local.DestinationWithNote
import com.etraveli.wanderlist.data.local.RegionEntity
import com.etraveli.wanderlist.data.local.RegionWithDestinations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeDestinationDao : DestinationDao {
    private val rows = linkedMapOf<String, DestinationEntity>()

    override suspend fun getAll(): List<DestinationEntity> =
        rows.values.sortedBy { it.name }

    override suspend fun upsertDestinations(destinations: List<DestinationEntity>) {
        destinations.forEach { entity ->
            rows[entity.iso2] = entity
        }
    }

    override suspend fun upsertRegions(regions: List<RegionEntity>) {
    }

    override fun observeWithNote(iso2: String): Flow<DestinationWithNote?> = flowOf(null)

    override fun observeRegion(name: String): Flow<RegionWithDestinations?> = flowOf(null)
}