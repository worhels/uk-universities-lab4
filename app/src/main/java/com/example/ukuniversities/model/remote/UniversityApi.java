package com.example.ukuniversities.model.remote;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface UniversityApi {
    @GET("search")
    Call<List<UniversityDto>> getUniversities(@Query("country") String country);
}
