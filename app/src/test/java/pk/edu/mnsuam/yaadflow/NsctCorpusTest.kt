package pk.edu.mnsuam.yaadflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.yaadflow.data.NsctCorpus
import pk.edu.mnsuam.yaadflow.data.SeedCorpus

class NsctCorpusTest {
    @Test
    fun nsctCorpus_coversAll10CoreSubjectsPlusPartB() {
        assertEquals(11, NsctCorpus.decks.size)
        val totalNsctCards = NsctCorpus.decks.sumOf { it.cards.size }
        assertTrue("Expected at least 85 NSCT cards, got $totalNsctCards", totalNsctCards >= 85)
        val combinedCards = (SeedCorpus.decks + NsctCorpus.decks).sumOf { it.cards.size }
        assertEquals(133, combinedCards)
    }

    @Test
    fun everyNsctCard_hasBilingualTextClozeAndTag() {
        NsctCorpus.decks.forEach { deck ->
            assertTrue("Deck title must start with NSCT: ${deck.title}", deck.title.startsWith("NSCT"))
            assertTrue("Urdu title blank for ${deck.title}", deck.titleUr.isNotBlank())
            deck.cards.forEach { card ->
                assertTrue("Front blank in ${deck.title}", card.front.isNotBlank())
                assertTrue("FrontUr blank for ${card.front}", card.frontUr.isNotBlank())
                assertTrue("Back blank for ${card.front}", card.back.isNotBlank())
                assertTrue("BackUr blank for ${card.front}", card.backUr.isNotBlank())
                assertTrue("Missing cloze markup for ${card.front}", card.cloze.contains("{{c1::") && card.cloze.contains("}}"))
                assertTrue("Missing nsct tag for ${card.front}", card.tags.contains("nsct"))
            }
        }
    }
}
