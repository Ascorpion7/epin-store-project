package backend.security;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initialize() throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            HttpTransport customTransport = createNoGzipHttpTransport();
            InputStream serviceAccount = new ClassPathResource("serviceAccountKey.json").getInputStream();

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount, () -> customTransport))
                    .setHttpTransport(customTransport)
                    .build();

            FirebaseApp.initializeApp(options);
        }
    }

    private HttpTransport createNoGzipHttpTransport() {
        HttpClient client = HttpClient.newHttpClient();

        return new HttpTransport() {
            @Override
            protected LowLevelHttpRequest buildRequest(String method, String url) {
                HttpRequest.Builder reqBuilder = HttpRequest.newBuilder().uri(URI.create(url));

                return new LowLevelHttpRequest() {
                    @Override
                    public void addHeader(String name, String value) {
                        String lower = name.toLowerCase();
                        if (!lower.equals("accept-encoding") && !lower.equals("content-length")
                                && !lower.equals("host") && !lower.equals("connection")
                                && !lower.equals("expect") && !lower.equals("upgrade")) {
                            reqBuilder.header(name, value);
                        }
                    }

                    @Override
                    public LowLevelHttpResponse execute() throws IOException {
                        try {
                            HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.noBody();
                            if (getStreamingContent() != null) {
                                ByteArrayOutputStream out = new ByteArrayOutputStream();
                                getStreamingContent().writeTo(out);
                                bodyPublisher = HttpRequest.BodyPublishers.ofByteArray(out.toByteArray());
                            }
                            reqBuilder.method(method, bodyPublisher);

                            HttpResponse<InputStream> response = client.send(
                                    reqBuilder.build(),
                                    HttpResponse.BodyHandlers.ofInputStream()
                            );

                            List<String> headerNames = new ArrayList<>();
                            List<String> headerValues = new ArrayList<>();
                            for (Map.Entry<String, List<String>> entry : response.headers().map().entrySet()) {
                                for (String val : entry.getValue()) {
                                    headerNames.add(entry.getKey());
                                    headerValues.add(val);
                                }
                            }

                            return new LowLevelHttpResponse() {
                                @Override
                                public InputStream getContent() {
                                    return response.body();
                                }

                                @Override
                                public String getContentEncoding() {
                                    return null;
                                }

                                @Override
                                public long getContentLength() {
                                    return response.headers().firstValueAsLong("Content-Length").orElse(-1L);
                                }

                                @Override
                                public String getContentType() {
                                    return response.headers().firstValue("Content-Type").orElse(null);
                                }

                                @Override
                                public String getStatusLine() {
                                    return "HTTP/1.1 " + response.statusCode();
                                }

                                @Override
                                public int getStatusCode() {
                                    return response.statusCode();
                                }

                                @Override
                                public String getReasonPhrase() {
                                    return "";
                                }

                                @Override
                                public int getHeaderCount() {
                                    return headerNames.size();
                                }

                                @Override
                                public String getHeaderName(int index) {
                                    return headerNames.get(index);
                                }

                                @Override
                                public String getHeaderValue(int index) {
                                    return headerValues.get(index);
                                }
                            };
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new IOException("HTTP istegi kesintiye ugradi", e);
                        }
                    }
                };
            }
        };
    }
}