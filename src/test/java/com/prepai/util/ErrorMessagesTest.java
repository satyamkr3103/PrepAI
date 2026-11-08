package com.prepai.util;

import com.prepai.exception.DatabaseException;
import com.prepai.exception.PrepAIException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ErrorMessagesTest {

    @Test
    void testNullReturnsGenericMessage() {
        assertEquals(Messages.GENERIC_ERROR, ErrorMessages.forThrowable(null));
    }

    @Test
    void testDatabaseExceptionReturnsDataLoadError() {
        DatabaseException ex = new DatabaseException("disk io failure");
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(ex));
    }

    @Test
    void testWrappedDatabaseExceptionReturnsDataLoadError() {
        RuntimeException wrapped = new RuntimeException("wrapped", new DatabaseException("nested sql error"));
        assertEquals(Messages.DATA_LOAD_ERROR, ErrorMessages.forThrowable(wrapped));
    }

    @Test
    void testPrepAIExceptionReturnsSpecificMessage() {
        PrepAIException ex = new PrepAIException("Invalid credentials entered.");
        assertEquals("Invalid credentials entered.", ErrorMessages.forThrowable(ex));
    }

    @Test
    void testPrepAIExceptionBlankMessageFallsBackToGeneric() {
        PrepAIException ex = new PrepAIException("   ");
        assertEquals(Messages.GENERIC_ERROR, ErrorMessages.forThrowable(ex));
    }

    @Test
    void testGenericExceptionsReturnGenericError() {
        NullPointerException npe = new NullPointerException();
        assertEquals(Messages.GENERIC_ERROR, ErrorMessages.forThrowable(npe));

        IllegalStateException ise = new IllegalStateException("bad state");
        assertEquals(Messages.GENERIC_ERROR, ErrorMessages.forThrowable(ise));
    }
}

