package com.takohi.sanctuary

import com.takohi.sanctuary.policy.Policies
import com.takohi.sanctuary.policy.PolicyCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogueTest {
    private fun keys(path: String): Set<String> {
        val f = File(path)
        assertTrue("fichier absent : ${f.absolutePath}", f.exists())
        return Regex("""<string name="([^"]+)"(?! translatable="false")""").findAll(f.readText()).map { it.groupValues[1] }.toSet()
    }

    @Test fun everyEnglishTextIsTranslatedToFrench() {
        val en = keys("src/main/res/values/strings.xml")
        val fr = keys("src/main/res/values-fr/strings.xml")
        assertEquals("textes sans traduction française", emptySet<String>(), en - fr)
        assertEquals("textes français sans anglais", emptySet<String>(), fr - en)
        assertTrue("catalogue trop petit : ${en.size}", en.size > 200)
    }

    @Test fun policyIdsAreUniqueAndEveryCategoryIsUsed() {
        val ids = Policies.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(26, ids.size)
        assertEquals(PolicyCategory.entries.toSet(), Policies.all.map { it.category }.toSet())
    }

    @Test fun availabilityFollowsAndroidVersion() {
        val faceIris = Policies.all.first { it.id == "noFaceIris" }
        assertTrue(!faceIris.available(27) && faceIris.available(28))
        val camera = Policies.all.first { it.id == "camera" }
        assertTrue(camera.available(24))
        assertTrue("chaque conseillée doit exister dès Android 7 ou être filtrée",
            Policies.all.filter { it.recommended }.all { it.minSdk in 24..29 })
    }
}
