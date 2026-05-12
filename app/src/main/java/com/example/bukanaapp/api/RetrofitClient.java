package com.example.bukanaapp.api;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // Al usar 'php artisan serve', la ruta comienza directamente en /api/
    public static final String BASE_URL = "https://unbrooding-scalpless-lillyana.ngrok-free.dev/api/";
//esta es la ruta principal de laravel

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request request = original.newBuilder()
                                .header("ngrok-skip-browser-warning", "true")
                                .build();
                        return chain.proceed(request);
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client) // <-- ¡ASEGÚRATE DE QUE ESTA LÍNEA ESTÉ AHÍ!
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

        }
        return retrofit.create(ApiService.class);
    }
}
