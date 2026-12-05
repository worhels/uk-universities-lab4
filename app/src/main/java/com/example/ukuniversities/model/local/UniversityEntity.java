package com.example.ukuniversities.model.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "universities")
public final class UniversityEntity {
    @PrimaryKey
    @NonNull
    public String id;
    @NonNull
    public String name;
    @NonNull
    public String country;
    @NonNull
    public String alphaTwoCode;
    public String stateProvince;
    @NonNull
    public String domainsJson;
    @NonNull
    public String webPagesJson;

    public UniversityEntity(@NonNull String id, @NonNull String name, @NonNull String country,
                            @NonNull String alphaTwoCode, String stateProvince,
                            @NonNull String domainsJson, @NonNull String webPagesJson) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.alphaTwoCode = alphaTwoCode;
        this.stateProvince = stateProvince;
        this.domainsJson = domainsJson;
        this.webPagesJson = webPagesJson;
    }
}
