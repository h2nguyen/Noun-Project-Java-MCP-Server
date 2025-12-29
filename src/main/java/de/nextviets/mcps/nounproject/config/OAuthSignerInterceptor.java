package de.nextviets.mcps.nounproject.config;

import oauth.signpost.OAuthConsumer;
import oauth.signpost.basic.DefaultOAuthConsumer;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

public class OAuthSignerInterceptor implements ClientHttpRequestInterceptor {

    private final OAuthConsumer consumer;

    public OAuthSignerInterceptor(final String consumerKey, final String consumerSecret) {
        this.consumer = new DefaultOAuthConsumer(consumerKey, consumerSecret);
    }

    @Override
    public ClientHttpResponse intercept(
            final HttpRequest request,
            final byte[] body,
            final ClientHttpRequestExecution execution
    ) throws IOException {
        try {
            consumer.sign(new HttpRequestAdapter(request));
        } catch (Exception e) {
            throw new IOException("Error signing request", e);
        }
        return execution.execute(request, body);
    }

    private static class HttpRequestAdapter implements oauth.signpost.http.HttpRequest {
        private final HttpRequest request;

        public HttpRequestAdapter(final HttpRequest request) {
            this.request = request;
        }

        @Override
        public String getMethod() {
            return request.getMethod().name();
        }

        @Override
        public String getRequestUrl() {
            return request.getURI().toString();
        }

        @Override
        public void setRequestUrl(String url) {
            // Not supported
        }

        @Override
        public void setHeader(String name, String value) {
            request.getHeaders().set(name, value);
        }

        @Override
        public String getHeader(String name) {
            return request.getHeaders().getFirst(name);
        }

        @Override
        public Map<String, String> getAllHeaders() {
            return request.getHeaders().entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().get(0)));
        }

        @Override
        public InputStream getMessagePayload() {
            return null;
        }

        @Override
        public String getContentType() {
            return request.getHeaders().getFirst("Content-Type");
        }

        @Override
        public Object unwrap() {
            return request;
        }
    }
}
