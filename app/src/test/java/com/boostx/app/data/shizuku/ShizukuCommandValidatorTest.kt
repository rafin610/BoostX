package com.boostx.app.data.shizuku

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShizukuCommandValidatorTest {

    @Test
    fun validator_allowsValidPackagesAndRejectsShellInjectionPayloads() {
        assertTrue(ShizukuCommandValidator.isValidPackageName("com.whatsapp"))
        assertTrue(ShizukuCommandValidator.isValidPackageName("com.zhiliaoapp.musically"))
        assertTrue(ShizukuCommandValidator.isValidProcessName("com.whatsapp:push"))

        assertFalse(ShizukuCommandValidator.isValidPackageName(""))
        assertFalse(ShizukuCommandValidator.isValidPackageName("singleword"))
        assertFalse(ShizukuCommandValidator.isValidPackageName("com.foo; rm -rf /"))
        assertFalse(ShizukuCommandValidator.isValidPackageName("com.foo && id"))
        assertFalse(ShizukuCommandValidator.isValidPackageName("com.foo | cat /etc/passwd"))
        assertFalse(ShizukuCommandValidator.isValidPackageName("com.foo`id`"))
        assertFalse(ShizukuCommandValidator.isValidPackageName("../system/app"))

        assertTrue(ShizukuCommandValidator.isValidTrimLevel("BACKGROUND"))
        assertTrue(ShizukuCommandValidator.isValidTrimLevel("COMPLETE"))
        assertFalse(ShizukuCommandValidator.isValidTrimLevel("BACKGROUND; id"))
    }
}
