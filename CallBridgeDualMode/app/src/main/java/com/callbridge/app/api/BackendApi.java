package com.callbridge.app.api;

import com.callbridge.app.model.AndroidCallStatusRequest;
import com.callbridge.app.model.AndroidDeviceRequest;
import com.callbridge.app.model.AndroidNextCall;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface BackendApi {

    @GET("android/next-call")
    Call<AndroidNextCall> getNextCall(@Query("deviceToken") String deviceToken);

    @POST("android/call-status")
    Call<Void> updateCallStatus(@Body AndroidCallStatusRequest request);

    @POST("android/register-device")
    Call<Void> registerDevice(@Body AndroidDeviceRequest request);
}
