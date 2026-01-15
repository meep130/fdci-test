package com.example.countryapp

import com.example.fortydegreecelsiustest.CountryResponse
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface CountryService {
    @GET("v3.1/all")
    fun getAllCountries(
        @Query("fields") fields: String = "name,region,capital"
    ): Single<List<CountryResponse>>
}

class CountryRepository {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://restcountries.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
        .build()

    private val service = retrofit.create(CountryService::class.java)

    fun getCountries(): Single<List<CountryResponse>> {
        return service.getAllCountries()
            .subscribeOn(Schedulers.io())
    }
}