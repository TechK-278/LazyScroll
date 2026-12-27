package com.lazyscroll.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Source-level regression checks ensuring backup exclusions, network permission blocks,
 * and accessibility privacy flags cannot be silently weakened in future commits.
 */
class BackupConfigurationTest {

    private fun mainResFile(relativePath: String): File {
        val direct = File("src/main/$relativePath")
        if (direct.exists()) return direct
        return File("app/src/main/$relativePath")
    }

    private fun stripXmlComments(xml: String): String =
        xml.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")

    @Test
    fun manifest_disablesBackupAndBlocksAllNetworkPermissions() {
        val manifest = stripXmlComments(mainResFile("AndroidManifest.xml").readText())
        assertTrue(manifest.contains("""android:allowBackup="false""""))
        assertTrue(manifest.contains("""android:fullBackupContent="@xml/backup_rules""""))
        assertTrue(manifest.contains("""android:dataExtractionRules="@xml/data_extraction_rules""""))
        assertFalse(manifest.contains("QUERY_ALL_PACKAGES"))
        assertFalse(manifest.contains("RECORD_AUDIO"))
        assertFalse(manifest.contains("ACCESS_FINE_LOCATION"))
        assertFalse(manifest.contains("READ_CONTACTS"))

        listOf(
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.ACCESS_WIFI_STATE",
            "android.permission.CHANGE_NETWORK_STATE"
        ).forEach { perm ->
            assertTrue(
                "Manifest must remove $perm via tools:node=remove",
                Regex("""$perm"[\s\S]*?tools:node="remove"""").containsMatchIn(manifest)
            )
        }
    }

    @Test
    fun accessibilityConfig_disablesWindowContentAndIsNotDisabilityTool() {
        val config = stripXmlComments(mainResFile("res/xml/accessibility_service_config.xml").readText())
        assertTrue(config.contains("""android:canRetrieveWindowContent="false""""))
        assertFalse(config.contains("""android:isAccessibilityTool="true""""))
        assertFalse(config.contains("""android:canTakeScreenshot="true""""))
    }

    @Test
    fun backupRules_excludeAllLocalDomains() {
        val legacyRules = mainResFile("res/xml/backup_rules.xml").readText()
        val extractionRules = mainResFile("res/xml/data_extraction_rules.xml").readText()

        listOf("sharedpref", "database", "file", "root", "external").forEach { domain ->
            assertTrue(
                "backup_rules.xml must exclude $domain",
                legacyRules.contains("""<exclude domain="$domain" path="." />""")
            )
            assertTrue(
                "data_extraction_rules.xml must exclude $domain",
                extractionRules.contains("""<exclude domain="$domain" path="." />""")
            )
        }
    }
}
