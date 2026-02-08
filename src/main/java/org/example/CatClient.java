package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CatClient {

    public static final String API_URL =
            "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";

    public static ObjectMapper mapper = new ObjectMapper();

    static void main(String[] args) {

        try {
            org.apache.http.impl.client.CloseableHttpClient httpClient = createHttpClient();
            HttpGet request = new HttpGet(API_URL);
            request.setHeader("Accept","application/json");
            CloseableHttpResponse response = httpClient.execute(request);

            try {
                String jsonResponse = null;

                for (var header : response.getAllHeaders()) {
                    System.out.println("     " + header.getName() + " % " + header.getValue());
                }
                jsonResponse = EntityUtils.toString(response.getEntity());
                System.out.println("Message body: " + jsonResponse);

                System.out.println();

                Cat[] cats = mapper.readValue(jsonResponse, Cat[].class);
                List<Cat> catsFiltered = Arrays.stream(cats)
                        .filter(value -> value.getUpvotes() != null && value.getUpvotes() > 0)
                        .collect(Collectors.toList());

                for (Cat cat : catsFiltered) {
                    System.out.println("ID: " + cat.getId());
                    System.out.println("Text: " + cat.getText());
                    System.out.println("Type: " + cat.getType());
                    System.out.println("User: " + cat.getUser());
                    System.out.println("Upvotes: " + cat.getUpvotes());
                    System.out.println();
                }

            } finally {
                response.close();
                httpClient.close();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());

        }
    }

    private static org.apache.http.impl.client.CloseableHttpClient createHttpClient() {
        return HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build()
                )
                .build();
    }
}
