package com.example.avatars.util;

import java.util.Locale;

public final class IdentifierParser {

    public enum Type { EMAIL, PHONE, NICKNAME }

    private IdentifierParser() {}

    public static ParsedIdentifier parse(String identifierRaw) {
        if (identifierRaw == null) throw new IllegalArgumentException("identifier is required");
        String identifier = identifierRaw.trim();

        if (identifier.contains("@")) {
            return new ParsedIdentifier(Type.EMAIL, identifier.toLowerCase(Locale.ROOT));
        }

        String phoneCandidate = identifier.replaceAll("[\\s\\-()]", "");
        if (phoneCandidate.matches("^\\+?\\d{7,15}$")) {
            return new ParsedIdentifier(Type.PHONE, phoneCandidate);
        }

        // fallback
        return new ParsedIdentifier(Type.NICKNAME, identifier.toLowerCase(Locale.ROOT));
    }

    public record ParsedIdentifier(Type type, String normalized) {}
}
