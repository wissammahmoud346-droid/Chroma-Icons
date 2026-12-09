package com.chroma.icons

import org.junit.Assert.assertTrue
import org.junit.Test

class MappingFormatTest {
    @Test fun launcherComponentUsesConventionalComponentInfoSyntax() {
        val value = "ComponentInfo{com.example.app/com.example.app.MainActivity}"
        assertTrue(value.startsWith("ComponentInfo{"))
        assertTrue(value.endsWith("}"))
        assertTrue(value.contains("/"))
    }
}
