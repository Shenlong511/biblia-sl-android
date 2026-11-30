package com.fran.bibliacatolica

import android.content.Context
import org.json.JSONObject
import java.util.Calendar

/**
 * Lee la Biblia desde assets (JSON locales, sin internet).
 * Tres traducciones offline:
 *  - "vbl": Versión Biblia Libre (+ Santa Biblia libre para los
 *    deuterocanónicos y Daniel 13-14), en assets/bible/.
 *  - "rv1909": Reina-Valera 1909 (dominio público), en assets/bible_rv1909/.
 *  - "bes": Biblia Sencilla Católica (66 libros de la Biblia en Español
 *    Sencillo + deuterocanónicos de la Santa Biblia libre), en assets/bible_bes/.
 *
 * v1.7: la caché es segura entre hilos (la búsqueda corre en segundo plano) y
 * ya no vuelve a unir Daniel 13-14 cada vez (en 1.6 salían 16 capítulos).
 */
class BibleRepository(private val context: Context) {

    companion object {
        const val TRANSLATION_VBL = "vbl"
        const val TRANSLATION_RV1909 = "rv1909"
        const val TRANSLATION_BES = "bes"

        val DEUTEROCANONICAL_IDS = setOf("TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA")

        fun translationLabel(translation: String): String =
            when (translation) {
                TRANSLATION_RV1909 -> "Reina-Valera 1909"
                TRANSLATION_BES -> "Biblia Sencilla Católica"
                else -> "Versión Biblia Libre"
            }

        /** Letras sin acento y en minúscula, sin cambiar el largo del texto
         *  (para buscar sin importar acentos y poder resaltar). */
        fun fold(s: String): String {
            val sb = StringBuilder(s.length)
            for (c in s) {
                sb.append(
                    when (c) {
                        'á', 'Á', 'à', 'À' -> 'a'
                        'é', 'É', 'è', 'È' -> 'e'
                        'í', 'Í', 'ì', 'Ì' -> 'i'
                        'ó', 'Ó', 'ò', 'Ò' -> 'o'
                        'ú', 'Ú', 'ù', 'Ù', 'ü', 'Ü' -> 'u'
                        else -> c.lowercaseChar()
                    }
                )
            }
            return sb.toString()
        }
    }

    val books: List<BookInfo> by lazy { loadIndex() }

    private val cache = LinkedHashMap<String, Book>()

    private fun loadIndex(): List<BookInfo> {
        val text = context.assets.open("bible/index.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(text).getJSONArray("books")
        val out = mutableListOf<BookInfo>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                BookInfo(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    testament = o.getString("testament"),
                    chapters = o.getInt("chapters"),
                    source = o.getString("source"),
                    sourceLabel = o.getString("sourceLabel")
                )
            )
        }
        return out
    }

    fun bookById(id: String): BookInfo? = books.firstOrNull { it.id == id }

    /** Posición del libro en el orden canónico (para ordenar guardados). */
    fun bookOrder(id: String): Int = books.indexOfFirst { it.id == id }.let { if (it < 0) 999 else it }

    /** Lee y convierte un JSON de assets. No usa la caché. */
    private fun readBook(assetPath: String): Book? = try {
        val text = context.assets.open(assetPath).bufferedReader().use { it.readText() }
        val root = JSONObject(text)
        val chaptersJson = root.getJSONArray("chapters")
        val info = BookInfo(
            id = root.getString("id"),
            name = root.getString("name"),
            testament = root.getString("testament"),
            chapters = chaptersJson.length(),
            source = root.getString("source"),
            sourceLabel = root.getString("sourceLabel")
        )
        val chapters = ArrayList<List<String>>(chaptersJson.length())
        for (c in 0 until chaptersJson.length()) {
            val vj = chaptersJson.getJSONArray(c)
            val verses = ArrayList<String>(vj.length())
            for (v in 0 until vj.length()) verses.add(vj.getString(v))
            chapters.add(verses)
        }
        val sources = ArrayList<String>()
        if (root.has("chapterSources")) {
            val s = root.getJSONArray("chapterSources")
            for (i in 0 until s.length()) sources.add(s.getString(i))
        }
        Book(info, chapters, sources)
    } catch (e: Exception) {
        null
    }

    /** Construye el libro pedido (sin caché). */
    private fun buildBook(id: String, translation: String): Book? {
        if (translation != TRANSLATION_RV1909 && translation != TRANSLATION_BES) {
            return readBook("bible/$id.json")
        }
        if (id in DEUTEROCANONICAL_IDS) return readBook("bible/$id.json")
        val dir = if (translation == TRANSLATION_RV1909) "bible_rv1909" else "bible_bes"
        val alt = readBook("$dir/$id.json") ?: return readBook("bible/$id.json")
        if (id == "DAN") {
            val spablm = readBook("bible/DAN.json")
            if (spablm != null && spablm.chapters.size == 14 && alt.chapters.size == 12) {
                val label = if (translation == TRANSLATION_RV1909)
                    "Reina-Valera 1909 (caps. 1–12) + Santa Biblia libre para el mundo (caps. 13–14, Susana y Bel)"
                else
                    "Biblia Sencilla Católica (caps. 1–12) + Santa Biblia libre para el mundo (caps. 13–14, Susana y Bel)"
                val info = alt.info.copy(chapters = 14, source = "$translation+spablm", sourceLabel = label)
                return Book(
                    info,
                    alt.chapters + spablm.chapters.subList(12, 14),
                    alt.chapterSources + listOf("spablm", "spablm")
                )
            }
        }
        return alt
    }

    /** Carga un libro (con caché de 4 libros, segura entre hilos). */
    fun loadBook(id: String, translation: String = TRANSLATION_VBL): Book? {
        val key = "$translation:$id"
        synchronized(cache) { cache[key]?.let { return it } }
        val book = buildBook(id, translation) ?: return null
        synchronized(cache) {
            if (cache.size >= 4) cache.remove(cache.keys.first())
            cache[key] = book
        }
        return book
    }

    fun getVerse(bookId: String, chapter: Int, verse: Int, translation: String = TRANSLATION_VBL): VerseRef? {
        val book = loadBook(bookId, translation) ?: return null
        if (chapter !in 1..book.chapters.size) return null
        val verses = book.chapters[chapter - 1]
        if (verse !in 1..verses.size) return null
        return VerseRef(bookId, book.info.name, chapter, verse, verses[verse - 1])
    }

    /** Versículo del día: rota por el día del año, 100% local. */
    fun dailyVerse(translation: String = TRANSLATION_VBL): VerseRef? {
        val refs = listOf(
            Triple("GEN", 1, 1), Triple("JHN", 3, 16), Triple("PSA", 23, 1),
            Triple("PSA", 119, 105), Triple("PRO", 3, 5), Triple("ISA", 41, 10),
            Triple("JER", 29, 11), Triple("MAT", 11, 28), Triple("MAT", 6, 33),
            Triple("LUK", 1, 37), Triple("ROM", 8, 28), Triple("ROM", 15, 13),
            Triple("PHP", 4, 13), Triple("PHP", 4, 6), Triple("HEB", 11, 1),
            Triple("JAS", 1, 5), Triple("1JN", 4, 8), Triple("PSA", 27, 1),
            Triple("PSA", 46, 1), Triple("ISA", 40, 31), Triple("MAT", 28, 20),
            Triple("JHN", 14, 27), Triple("ROM", 12, 2), Triple("GAL", 5, 22),
            Triple("EPH", 2, 8), Triple("COL", 3, 23), Triple("1PE", 5, 7),
            Triple("PSA", 34, 8), Triple("PRO", 18, 10), Triple("MIC", 6, 8)
        )
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val (b, c, v) = refs[day % refs.size]
        return getVerse(b, c, v, translation)
    }

    /**
     * Búsqueda offline: primero como cita ("Juan 3", "Jn 3:16"); si no, texto
     * sin importar mayúsculas ni acentos. No usa la caché (no la satura) y se
     * detiene en 100 resultados.
     */
    fun search(query: String, translation: String = TRANSLATION_VBL): List<VerseRef> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        parseReference(q, translation)?.let { return it }
        val needle = fold(q)
        val out = mutableListOf<VerseRef>()
        for (info in books) {
            val book = synchronized(cache) { cache["$translation:${info.id}"] }
                ?: buildBook(info.id, translation) ?: continue
            for ((ci, verses) in book.chapters.withIndex()) {
                for ((vi, text) in verses.withIndex()) {
                    if (fold(text).contains(needle)) {
                        out.add(VerseRef(info.id, info.name, ci + 1, vi + 1, text))
                        if (out.size >= 100) return out
                    }
                }
            }
        }
        return out
    }

    private fun parseReference(q: String, translation: String): List<VerseRef>? {
        val m = Regex("""^(.+?)\s+(\d+)(?::(\d+)(?:-(\d+))?)?$""").matchEntire(q) ?: return null
        val namePart = fold(m.groupValues[1].trim()).replace(".", "")
        val chapter = m.groupValues[2].toIntOrNull() ?: return null
        val vFrom = m.groupValues[3].toIntOrNull()
        val vTo = m.groupValues[4].toIntOrNull() ?: vFrom
        val info = books.firstOrNull { fold(it.name) == namePart }
            ?: books.firstOrNull { fold(it.name).startsWith(namePart) }
            ?: books.firstOrNull { fold(it.name).replace(" ", "") == namePart.replace(" ", "") }
            ?: return null
        val book = loadBook(info.id, translation) ?: return null
        if (chapter !in 1..book.chapters.size) return null
        val verses = book.chapters[chapter - 1]
        val out = mutableListOf<VerseRef>()
        if (vFrom == null) {
            for ((i, t) in verses.withIndex()) if (t.isNotBlank()) out.add(VerseRef(info.id, info.name, chapter, i + 1, t))
        } else {
            for (v in vFrom..(vTo ?: vFrom)) {
                if (v in 1..verses.size && verses[v - 1].isNotBlank())
                    out.add(VerseRef(info.id, info.name, chapter, v, verses[v - 1]))
            }
        }
        return out
    }
}
