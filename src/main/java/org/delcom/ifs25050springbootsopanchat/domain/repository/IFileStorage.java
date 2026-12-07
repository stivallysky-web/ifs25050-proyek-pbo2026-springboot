package org.delcom.ifs25050springbootsopanchat.domain.repository;

import java.io.InputStream;

public interface IFileStorage {
    String store(String originalFilename, InputStream content, long sizeBytes);
}
