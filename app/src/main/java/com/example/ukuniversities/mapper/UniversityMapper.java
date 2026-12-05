package com.example.ukuniversities.mapper;

import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.model.remote.UniversityDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class UniversityMapper {
    private static final ObjectMapper JSON = new ObjectMapper();

    private UniversityMapper() { }

    public static UniversityEntity toEntity(UniversityDto dto) {
        String name = clean(dto.name);
        String country = clean(dto.country);
        String alphaTwoCode = clean(dto.alphaTwoCode);
        List<String> domains = safeList(dto.domains);
        List<String> websites = safeList(dto.webPages);
        String identity = country + "|" + alphaTwoCode + "|" + name;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(identity.getBytes(StandardCharsets.UTF_8));
            StringBuilder id = new StringBuilder();
            for (byte value : digest) id.append(String.format("%02x", value));
            return new UniversityEntity(id.toString(), name, country, alphaTwoCode,
                    dto.stateProvince, write(domains), write(websites));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public static List<String> readList(String json) {
        try {
            return JSON.readValue(json, new TypeReference<List<String>>() { });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    private static String write(List<String> values) {
        try {
            return JSON.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to encode university data", e);
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static List<String> safeList(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.trim().isEmpty()) result.add(value.trim());
            }
        }
        return result;
    }
}
