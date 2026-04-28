package com.vickllny.zz;

import com.aliyun.auth.credentials.provider.DefaultCredentialProvider;
import com.aliyun.auth.credentials.provider.EnvironmentVariableCredentialProvider;
import com.aliyun.sdk.service.ocr_api20210707.AsyncClient;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicRequest;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicResponse;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeBasicResponseBody;
import com.google.gson.Gson;
import darabonba.core.client.ClientOverrideConfiguration;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class OCRTests {

    @Test
    public void corTest() throws ExecutionException, InterruptedException {
        EnvironmentVariableCredentialProvider provider = EnvironmentVariableCredentialProvider.create();

        // Configure the Client
        try (AsyncClient client = AsyncClient.builder()
                //.httpClient(httpClient) // Use the configured HttpClient, otherwise use the default HttpClient (Apache HttpClient)
                .credentialsProvider(provider)
                //.serviceConfiguration(Configuration.create()) // Service-level configuration
                // Client-level configuration rewrite, can set Endpoint, Http request parameters, etc.
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                // Endpoint 请参考 https://api.aliyun.com/product/ocr-api
                                .setEndpointOverride("ocr-api.cn-hangzhou.aliyuncs.com")
                        //.setConnectTimeout(Duration.ofSeconds(30))
                )
                .build()) {

            // Parameter settings for API request
            RecognizeBasicRequest recognizeBasicRequest = RecognizeBasicRequest.builder()
                    .url("https://ts4.tc.mm.bing.net/th/id/OIP-C.1b-V23uPf8qmykPkXQhSpQHaJ4?rs=1&pid=ImgDetMain&o=7&rm=3")
                    .needRotate(false)
                    // Request-level configuration rewrite, can set Http request parameters, etc.
                    // .requestConfiguration(RequestConfiguration.create().setHttpHeaders(new HttpHeaders()))
                    .build();

            // Asynchronously get the return value of the API request
            CompletableFuture<RecognizeBasicResponse> response = client.recognizeBasic(recognizeBasicRequest);
            // Synchronously get the return value of the API request
            RecognizeBasicResponse resp = response.get();
            final RecognizeBasicResponseBody body = resp.getBody();
            System.out.println(new Gson().toJson(body));
            // Asynchronous processing of return values
            /*response.thenAccept(resp -> {
                System.out.println(new Gson().toJson(resp));
            }).exceptionally(throwable -> { // Handling exceptions
                System.out.println(throwable.getMessage());
                return null;
            });*/

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
