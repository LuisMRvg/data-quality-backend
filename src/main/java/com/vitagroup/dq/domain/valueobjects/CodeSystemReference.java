package com.vitagroup.dq.domain.valueobjects;

import java.util.Optional;

/**
 * Immutable value object representing a reference to a code system for validation.
 */
public record CodeSystemReference(
    String system,
    Optional<String> version,
    Optional<String> url
) {
    public CodeSystemReference {
        if (system == null || system.isBlank()) {
            throw new IllegalArgumentException("System cannot be null or blank");
        }
        if (version == null) {
            version = Optional.empty();
        }
        if (url == null) {
            url = Optional.empty();
        }
    }
    
    /**
     * Convenience constructor with just system name
     */
    public CodeSystemReference(String system) {
        this(system, Optional.empty(), Optional.empty());
    }
    
    /**
     * Convenience constructor with system and version
     */
    public CodeSystemReference(String system, String version) {
        this(system, Optional.of(version), Optional.empty());
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(system);
        version.ifPresent(v -> sb.append("|").append(v));
        url.ifPresent(u -> sb.append(" (").append(u).append(")"));
        return sb.toString();
    }
}
