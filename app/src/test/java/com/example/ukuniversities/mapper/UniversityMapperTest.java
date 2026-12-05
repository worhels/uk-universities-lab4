package com.example.ukuniversities.mapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.model.remote.UniversityDto;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public final class UniversityMapperTest {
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
    }
}
