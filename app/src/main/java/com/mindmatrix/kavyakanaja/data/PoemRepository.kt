package com.mindmatrix.kavyakanaja.data

import android.content.Context
import com.google.gson.Gson
import com.mindmatrix.kavyakanaja.R
import com.mindmatrix.kavyakanaja.model.Poem
import com.mindmatrix.kavyakanaja.model.PoemCollection
import com.mindmatrix.kavyakanaja.model.Poet
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class PoemRepository(private val context: Context) {
    private var poemCollection: PoemCollection? = null

    init {
        loadPoems()
    }

    private fun loadPoems() {
        try {
            val inputStream = context.resources.openRawResource(R.raw.poems)
            val reader = InputStreamReader(inputStream)
            poemCollection = Gson().fromJson(reader, PoemCollection::class.java)
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllPoems(): List<Poem> {
        return poemCollection?.poems ?: emptyList()
    }

    fun getPoemOfTheDay(): Poem? {
        val poems = getAllPoems()
        if (poems.isEmpty()) return null
        
        // Calculate index based on days since epoch
        val epochDate = LocalDate.of(2024, 1, 1)
        val today = LocalDate.now()
        val daysSinceEpoch = ChronoUnit.DAYS.between(epochDate, today)
        val index = (daysSinceEpoch % poems.size).toInt()
        
        return poems[index]
    }

    fun getPoemById(id: Int): Poem? {
        return getAllPoems().find { it.id == id }
    }

    fun getAllPoets(): List<Poet> {
        return poemCollection?.poets ?: emptyList()
    }

    fun getPoetById(id: Int): Poet? {
        return getAllPoets().find { it.id == id }
    }

    fun getPoetByName(name: String): Poet? {
        return getAllPoets().find { it.name == name }
    }

    fun getPoemsByPoet(poetName: String): List<Poem> {
        return getAllPoems().filter { it.poet == poetName }
    }
}
