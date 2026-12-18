package com.example.soskhancap;

import static org.junit.Assert.assertEquals;

import com.example.soskhancap.data.SosDbHelper;

import org.junit.Test;

public class PhoneNormalizeTest {

    @Test
    public void normalizeRemovesSpacesDashesAndParentheses() {
        assertEquals("0901234567", SosDbHelper.normalizePhone("0901 234-567"));
        assertEquals("+84901234567", SosDbHelper.normalizePhone("+84 (901) 234 567"));
    }

    @Test
    public void normalizeHandlesEmptyAndNullSafely() {
        assertEquals("", SosDbHelper.normalizePhone(null));
        assertEquals("", SosDbHelper.normalizePhone("   "));
    }
}
