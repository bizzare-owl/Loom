package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.config.IntegrationRequest;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.http.HttpClient;

@RequiredArgsConstructor
public class Executor {

    private final IntegrationRequest integrationRequest;

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        try {
            HttpURLConnection request = (HttpURLConnection) integrationRequest.url().openConnection();
            request.setRequestMethod(integrationRequest.httpMethod());
            integrationRequest.headers().forEach(request::setRequestProperty);
//            request.setDoOutput(true);
//
//            try (DataOutputStream outputStream = new DataOutputStream(request.getOutputStream())) {
//                outputStream.writeBytes(
//                        integrationRequest.params().entrySet().stream()
//                                .map(e -> e.getKey() + "=" + e.getValue())
//                                .map(p -> URLEncoder.encode(p, StandardCharsets.UTF_8))
//                                .reduce((a, b) -> a + "&" + b).orElse("")
//                );
//                outputStream.flush();
//            }

            InputStream inputStream = request.getResponseCode() > 299 ? request.getErrorStream() : request.getInputStream();
            try (BufferedReader response = new BufferedReader(new InputStreamReader(inputStream))) {
                String s = response.readLine();
                while (s != null) {
                    System.out.println(s);
                    s = response.readLine();
                }
            }

        } catch (IOException ioe) {
            throw new RuntimeException(ioe);
        }
    }

}
