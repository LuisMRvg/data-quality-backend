package com.vitagroup.dq.domain.valueobjects;

import com.vitagroup.dq.domain.enums.PathType;

/**
 * Immutable value object representing a path to extract data from a resource.
 * Can be an OpenEHR path, JSONPath, or FHIR path.
 */
public record DataPath(
    String path,
    PathType pathType
) {
    public DataPath {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or blank");
        }
        if (pathType == null) {
            throw new IllegalArgumentException("PathType cannot be null");
        }
    }
    
    @Override
    public String toString() {
        return pathType.getValue() + ":" + path;
    }
}
