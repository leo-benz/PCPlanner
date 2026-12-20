import org.docx4j.TextUtils
import org.docx4j.model.datastorage.migration.VariablePrepare
import org.docx4j.openpackaging.packages.WordprocessingMLPackage
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LetterTemplateTest {

    private val placeholders = mapOf(
        "firstName" to "Ehepaar",
        "lastName" to "Mustermann",
        "address" to "Musterstraße 1",
        "letterDate" to "Januar 2027",
        "greeting" to "Sehr geehrtes Ehepaar",
        "occasion" to "ein besonderes Ehejubiläum",
        "eventPronoun" to "Ihrer",
        "eventDescription" to "Goldenen Hochzeit",
        "standchenDate" to "14.03.2027",
        "standchenFeedbackDate" to "09.03.2027",
    )

    private fun render(resource: String): String {
        val stream = this::class.java.getResourceAsStream(resource) ?: error("Resource $resource not found")
        val pkg = WordprocessingMLPackage.load(stream)
        VariablePrepare.prepare(pkg)
        pkg.mainDocumentPart.variableReplace(placeholders)
        return TextUtils.getText(pkg.mainDocumentPart.contents)
    }

    @Test
    fun regularTemplateFillsAllPlaceholders() {
        val text = render("/Anschreiben_Jubilare.docx")
        assertFalse(text.contains("\${"), "Unreplaced placeholder in: $text")
        assertTrue(text.contains("Ehepaar Mustermann"))
        assertTrue(text.contains("Sehr geehrtes Ehepaar Mustermann,"))
        assertTrue(text.contains("ein besonderes Ehejubiläum ansteht"))
        assertTrue(text.contains("Zu Ihrer bevorstehenden Goldenen Hochzeit"))
        assertTrue(text.contains("14.03.2027"))
        assertTrue(text.contains("Dienstag, den 09.03.2027"))
        assertTrue(text.contains("Kontaktpersonen"))
    }

    @Test
    fun holidayTemplateFillsAllPlaceholders() {
        val text = render("/Anschreiben_Jubilare_Ferien.docx")
        assertFalse(text.contains("\${"), "Unreplaced placeholder in: $text")
        assertTrue(text.contains("Zu Ihrer Goldenen Hochzeit"))
        assertTrue(text.contains("Ständchen-Konzert"))
        assertTrue(text.contains("14.03.2027"))
        assertFalse(text.contains("Fahrgelegenheit"))
        assertTrue(text.contains("Kontaktpersonen"))
    }
}
