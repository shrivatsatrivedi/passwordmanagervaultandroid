package com.example.passwordmanager

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.passwordmanager.data.crypto.CryptoManager
import com.example.passwordmanager.data.db.AppDatabase
import com.example.passwordmanager.data.model.Credential
import com.example.passwordmanager.data.repository.CredentialRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CredentialRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: CredentialRepository
    private lateinit var crypto: CryptoManager

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        crypto = CryptoManager()
        repository = CredentialRepository(db.credentialDao(), crypto)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun saveThenReadReturnsSamePlaintext() = runBlocking {
        val id = repository.save(
            Credential(
                title = "GitHub",
                url = "github.com",
                username = "octocat",
                password = "s3cr3t-P@ss",
                notes = "work account"
            )
        )
        val loaded = repository.getById(id)!!
        assertEquals("octocat", loaded.username)
        assertEquals("s3cr3t-P@ss", loaded.password)
        assertEquals("work account", loaded.notes)
    }

    @Test
    fun passwordIsStoredEncryptedNotPlaintext() = runBlocking {
        val id = repository.save(
            Credential(title = "Bank", username = "me", password = "PlAiNtExT123")
        )
        val raw = db.credentialDao().getById(id)!!
        assertNotEquals("PlAiNtExT123", raw.passwordEnc)
        // And the stored ciphertext must decrypt back to the original.
        assertEquals("PlAiNtExT123", crypto.decrypt(raw.passwordEnc))
    }

    @Test
    fun updateChangesStoredValues() = runBlocking {
        val id = repository.save(Credential(title = "X", username = "a", password = "p1"))
        repository.save(repository.getById(id)!!.copy(password = "p2"))
        assertEquals("p2", repository.getById(id)!!.password)
    }

    @Test
    fun deleteRemovesCredential() = runBlocking {
        val id = repository.save(Credential(title = "Temp", username = "t", password = "p"))
        repository.delete(id)
        assertNull(repository.getById(id))
    }

    @Test
    fun observeCredentialsReturnsDecryptedList() = runBlocking {
        repository.save(Credential(title = "A", username = "ua", password = "pa"))
        repository.save(Credential(title = "B", username = "ub", password = "pb"))
        val list = repository.observeCredentials().first()
        assertEquals(2, list.size)
        assertEquals(setOf("pa", "pb"), list.map { it.password }.toSet())
    }
}
