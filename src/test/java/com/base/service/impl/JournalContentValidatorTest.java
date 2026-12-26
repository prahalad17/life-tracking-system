package com.base.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JournalContentValidatorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final JournalContentValidator validator = new JournalContentValidator();

    @Test
    void acceptsSupportedStructuredDocument() throws Exception {
        var content = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"A note","marks":[{"type":"bold"}]}]}]}
                """);
        assertDoesNotThrow(() -> validator.validate(content));
    }

    @Test
    void rejectsUnsafeLinkScheme() throws Exception {
        var content = mapper.readTree("""
                {"type":"doc","content":[{"type":"paragraph","content":[{"type":"text","text":"open","marks":[{"type":"link","attrs":{"href":"javascript:alert(1)"}}]}]}]}
                """);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(content));
    }

    @Test
    void rejectsUnsupportedDocumentNode() throws Exception {
        var content = mapper.readTree("""
                {"type":"doc","content":[{"type":"image","attrs":{"src":"https://example.test/a.png"}}]}
                """);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(content));
    }
}
