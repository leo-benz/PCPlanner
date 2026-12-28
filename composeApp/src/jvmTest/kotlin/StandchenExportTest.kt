import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import model.AnniversaryJubilar
import model.BirthdayJubilar
import model.Gender
import model.Standchen
import model.StandchenWithJubilare
import viewmodel.buildCsvContent
import kotlin.test.Test
import kotlin.test.assertEquals

class StandchenExportTest {

    @Test
    fun standchenAddedLaterAreReturnedInChronologicalOrder() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<AppDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
        try {
            val dao = database.standchenDao()
            dao.insert(listOf(Standchen(LocalDate(2027, 1, 3)), Standchen(LocalDate(2027, 1, 17))))
            dao.insert(Standchen(LocalDate(2027, 1, 10)))

            assertEquals(
                listOf(LocalDate(2027, 1, 3), LocalDate(2027, 1, 10), LocalDate(2027, 1, 17)),
                dao.getStandchenWithJubilare(2027).first().map { it.standchen.date }
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun exportContainsBirthAndWeddingDates() {
        val birthday = BirthdayJubilar(
            lastName = "Muster",
            originalJubilarDate = LocalDate(1947, 1, 5),
            address = "Hauptstr. 1",
            firstName = "Erika",
            gender = Gender.FEMALE
        )
        val anniversary = AnniversaryJubilar(
            lastName = "Beispiel",
            originalJubilarDate = LocalDate(1977, 1, 7),
            address = "Nebenstr. 2"
        )
        val standchen = Standchen(LocalDate(2027, 1, 10))

        val lines = buildCsvContent(listOf(StandchenWithJubilare(standchen, listOf(birthday, anniversary))), 2027)
            .lines().filter { it.isNotBlank() }

        assertEquals(
            listOf(
                "Name,Datum,Anlass,Geburts-/Hochzeitsdatum,Adresse,Antwort",
                "Erika Muster,10. Januar,80. Geburtstag,05.01.1947,Hauptstr. 1,",
                "Ehepaar Beispiel,10. Januar,Goldene Hochzeit,07.01.1977,Nebenstr. 2,"
            ),
            lines
        )
    }
}
