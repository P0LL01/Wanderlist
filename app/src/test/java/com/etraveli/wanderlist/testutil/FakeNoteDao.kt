package com.etraveli.wanderlist.testutil

import com.etraveli.wanderlist.data.local.NoteDao
import com.etraveli.wanderlist.data.local.NoteEntity

class FakeNoteDao : NoteDao {
    override suspend fun get(iso2: String): NoteEntity? = null
    override suspend fun insert(note: NoteEntity) = Unit
    override suspend fun update(note: NoteEntity) = Unit
    override suspend fun delete(note: NoteEntity) = Unit
}