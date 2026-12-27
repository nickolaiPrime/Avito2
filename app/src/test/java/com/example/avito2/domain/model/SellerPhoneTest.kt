package com.example.avito2.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SellerPhoneTest {
    @Test
    fun trimsWhitespace() {
        assertEquals("+1234567", "  +1234567      ".validSellerPhoneOrNull())
    }

    @Test
    fun acceptsMaximumLength() {
        assertEquals("123456789012345", "123456789012345".validSellerPhoneOrNull())
    }

    @Test
    fun rejectsTooLongPhone() {
        assertNull("1234567890123456".validSellerPhoneOrNull())
    }

    @Test
    fun rejectsTooShortPhone() {
        assertNull("123456".validSellerPhoneOrNull())
    }

    @Test
    fun rejectsInvalidCharacters() {
        assertNull("12+34567".validSellerPhoneOrNull())
    }

    @Test
    fun rejectsPhoneWithSpace() {
        assertNull("123 123123".validSellerPhoneOrNull())
    }

    @Test
    fun rejectsBlankPhone() {
        assertNull("".validSellerPhoneOrNull())
    }

    @Test
    fun returnsNullForNullPhone() {
        assertNull(null.validSellerPhoneOrNull())
    }
}