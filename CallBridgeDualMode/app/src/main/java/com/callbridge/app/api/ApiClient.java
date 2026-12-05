package com.callbridge.app.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static String baseUrl;
    private static Retrofit retrofit;

    public static void configure(String url) {
        if (url == null || url.trim().isEmpty()) {
            return;
        }

        String normalized = url.trim();
        if (!normalized.endsWith("/")) {
            normalized += "/";
        }

        if (!normalized.equals(baseUrl)) {
            baseUrl = normalized;
            retrofit = null;
        }
    }

    public static BackendApi getApi() {
        if (baseUrl == null || baseUrl.isEmpty()) {
            throw new IllegalStateException("Backend URL is not configured");
        }

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(BackendApi.class);
    }
}
