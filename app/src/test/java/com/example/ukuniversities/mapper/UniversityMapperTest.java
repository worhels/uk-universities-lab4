package com.example.ukuniversities.mapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.example.ukuniversities.model.remote.UniversityDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.example.ukuniversities.model.local.UniversityEntity;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class UniversityMapperTest {
    @Test
    public void jacksonDeserializesUniversityFieldsAndIgnoresUnknownFields() throws Exception {
        String json = "[{\"name\":\"North University\",\"country\":\"United Kingdom\","
                + "\"alpha_two_code\":\"GB\",\"state-province\":\"North\","
                + "\"domains\":[\"north.ac.uk\"],\"web_pages\":[\"https://north.ac.uk\"],"
                + "\"future_field\":true}]";

        List<UniversityDto> universities = new ObjectMapper().readValue(
                json, new TypeReference<List<UniversityDto>>() { });

        assertEquals(1, universities.size());
        UniversityDto university = universities.get(0);
        assertEquals("North University", university.name);
        assertEquals("GB", university.alphaTwoCode);
        assertEquals("North", university.stateProvince);
        assertEquals(Collections.singletonList("north.ac.uk"), university.domains);
        assertEquals(Collections.singletonList("https://north.ac.uk"), university.webPages);
    }

    @Test
    public void mapsDtoAndProducesStableIdentity() {
        UniversityDto dto = new UniversityDto();
        dto.name = "  Example University ";
        dto.country = "United Kingdom";
        dto.alphaTwoCode = "GB";
        dto.domains = Arrays.asList("example.ac.uk");
        dto.webPages = Arrays.asList("https://example.ac.uk");

        UniversityEntity first = UniversityMapper.toEntity(dto);
        UniversityEntity second = UniversityMapper.toEntity(dto);

        assertEquals("Example University", first.name);
        assertEquals("GB", first.alphaTwoCode);
        assertEquals(first.id, second.id);
        assertEquals(Collections.singletonList("example.ac.uk"), UniversityMapper.readList(first.domainsJson));
        assertNotNull(first.webPagesJson);
    }

    @Test
    public void handlesMissingCollectionsAndMalformedCachedJson() {
        UniversityDto dto = new UniversityDto();
        dto.name = "North College";
        dto.country = "United Kingdom";
        UniversityEntity entity = UniversityMapper.toEntity(dto);

        assertEquals(Collections.emptyList(), UniversityMapper.readList(entity.domainsJson));
        assertEquals(Collections.emptyList(), UniversityMapper.readList("not-json"));
        assertNull(entity.stateProvince);
    }
}
