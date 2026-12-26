package com.base.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;

@Component
public class JournalContentValidator {
    private static final Set<String> NODES = Set.of("doc", "paragraph", "heading", "text", "bulletList", "orderedList", "listItem", "blockquote", "hardBreak", "horizontalRule", "codeBlock");
    private static final Set<String> MARKS = Set.of("bold", "italic", "underline", "strike", "code", "link");

    public void validate(JsonNode content) {
        if (content == null || !content.isObject() || !"doc".equals(text(content.get("type"))) || !content.path("content").isArray()) {
            throw new IllegalArgumentException("content must be a TipTap document with a doc root and content array");
        }
        if (content.toString().length() > 500_000) throw new IllegalArgumentException("content is too large");
        validateNode(content, 0);
    }

    private void validateNode(JsonNode node, int depth) {
        if (depth > 40) throw new IllegalArgumentException("content nesting is too deep");
        if (!node.isObject() || !NODES.contains(text(node.get("type")))) throw new IllegalArgumentException("content contains an unsupported node");
        JsonNode marks = node.get("marks");
        if (marks != null) {
            if (!marks.isArray()) throw new IllegalArgumentException("content marks must be an array");
            for (JsonNode mark : marks) {
                String type = text(mark.get("type"));
                if (!mark.isObject() || !MARKS.contains(type)) throw new IllegalArgumentException("content contains an unsupported mark");
                if ("link".equals(type)) validateLink(mark.path("attrs").path("href").asText(null));
            }
        }
        JsonNode children = node.get("content");
        if (children != null) {
            if (!children.isArray()) throw new IllegalArgumentException("node content must be an array");
            children.forEach(child -> validateNode(child, depth + 1));
        }
        if ("text".equals(text(node.get("type"))) && (node.get("text") == null || !node.get("text").isTextual())) {
            throw new IllegalArgumentException("text nodes must contain text");
        }
    }

    private void validateLink(String href) {
        if (href == null || href.length() > 2048) throw new IllegalArgumentException("link marks require a valid href");
        try {
            URI uri = new URI(href);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("mailto"))) {
                throw new IllegalArgumentException("journal links must use http, https, or mailto");
            }
        } catch (URISyntaxException ex) { throw new IllegalArgumentException("journal link href is invalid"); }
    }

    private static String text(JsonNode node) { return node != null && node.isTextual() ? node.asText() : ""; }
}
