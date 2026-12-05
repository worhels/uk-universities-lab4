package com.example.ukuniversities.model.remote;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class UniversityDto {
    @JsonProperty("name")
    public String name;
    @JsonProperty("country")
    public String country;
    @JsonProperty("alpha_two_code")
    public String alphaTwoCode;
    @JsonProperty("state-province")
    public String stateProvince;
    @JsonProperty("domains")
    public List<String> domains;
    @JsonProperty("web_pages")
    public List<String> webPages;
}
