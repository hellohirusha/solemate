package com.hirusha.solemate;

import org.junit.Test;

import com.hirusha.solemate.utils.ValidationUtils;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void passwordsMatch_onlyWhenBothValuesAreEqual() {
        assertTrue(ValidationUtils.isPasswordsMatch("secret123", "secret123"));
        assertFalse(ValidationUtils.isPasswordsMatch("secret123", "secret124"));
        assertFalse(ValidationUtils.isPasswordsMatch(null, "secret123"));
    }
}
