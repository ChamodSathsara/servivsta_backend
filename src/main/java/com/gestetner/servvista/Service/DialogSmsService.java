package com.gestetner.servvista.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestetner.servvista.Events.BreakdownCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

@Service
public class DialogSmsService {
    private static final Logger log = LoggerFactory.getLogger(DialogSmsService.class);
    private static final DateTimeFormatter CREATED_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter VISIT_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final boolean enabled;
    private final String apiUrl;
    private final String user;
    private final String password;
    private final String mask;
    private final String clientRef;
    private final String campaignName;

    public DialogSmsService(
            ObjectMapper objectMapper,
            @Value("${app.sms.enabled:false}") boolean enabled,
            @Value("${app.sms.api-url:https://richcommunication.dialog.lk/api/sms/send}") String apiUrl,
            @Value("${app.sms.user:}") String user,
            @Value("${app.sms.password:}") String password,
            @Value("${app.sms.mask:}") String mask,
            @Value("${app.sms.client-ref:}") String clientRef,
            @Value("${app.sms.campaign-name:ServVista}") String campaignName) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.apiUrl = apiUrl;
        this.user = user;
        this.password = password;
        this.mask = mask;
        this.clientRef = clientRef;
        this.campaignName = campaignName;
        this.httpClient = buildHttpClient();
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendBreakdownCreatedSms(BreakdownCreatedEvent event) {
        if (!enabled) {
            log.debug("Breakdown SMS is disabled; skipping {}", event.breakdownNumber());
            return;
        }
        if (user.isBlank() || password.isBlank() || mask.isBlank() || clientRef.isBlank()) {
            log.error("Breakdown SMS is enabled but Dialog SMS credentials are incomplete");
            return;
        }

        try {
            String number = normalizeMobileNumber(event.contactMobileNumber());
            String message = buildMessage(event);
            Map<String, Object> sms = Map.of(
                    "clientRef", clientRef,
                    "number", number,
                    "mask", mask,
                    "text", message,
                    "campaignName", campaignName);
            String body = objectMapper.writeValueAsString(Map.of("messages", List.of(sms)));
            String created = ZonedDateTime.now(ZoneId.of("Asia/Colombo")).format(CREATED_FORMAT);

            HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(20))
                    .header("USER", user)
                    .header("DIGEST", md5(password))
                    .header("CREATED", created)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode responseJson = objectMapper.readTree(response.body());
            String result = responseJson.path("resultDesc").asText("");
            if (response.statusCode() >= 200 && response.statusCode() < 300
                    && "SUCCESS".equalsIgnoreCase(result)) {
                log.info("Breakdown SMS sent for {}", event.breakdownNumber());
            } else {
                log.error("Dialog SMS rejected breakdown {}: HTTP {}, result {}",
                        event.breakdownNumber(), response.statusCode(), result);
            }
        } catch (Exception exception) {
            log.error("Unable to send breakdown SMS for {}: {}",
                    event.breakdownNumber(), exception.getMessage(), exception);
        }
    }

    private String buildMessage(BreakdownCreatedEvent event) {
        String arrival = event.expectedCompletionAt() == null
                ? "Technician " + event.technicianName() + " will contact you shortly."
                : "Technician " + event.technicianName() + " will attend at "
                  + event.expectedCompletionAt().format(VISIT_FORMAT) + ".";
        return "Dear " + event.contactPersonName() + ", breakdown "
               + event.breakdownNumber() + " has been logged for machine "
               + event.machineReferenceNumber() + ". " + arrival + " - ServVista";
    }

    private String normalizeMobileNumber(String raw) {
        String number = raw == null ? "" : raw.replaceAll("[^0-9]", "");
        if (number.startsWith("0") && number.length() == 10) {
            number = "94" + number.substring(1);
        } else if (number.startsWith("7") && number.length() == 9) {
            number = "94" + number;
        }
        if (!number.matches("94\\d{9}")) {
            throw new IllegalArgumentException("Invalid Sri Lankan mobile number");
        }
        return number;
    }

    private String md5(String value) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    private HttpClient buildHttpClient() {
        HttpClient.Builder builder = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10));
        if (!System.getProperty("os.name", "").toLowerCase().contains("windows")) {
            return builder.build();
        }
        try {
            X509TrustManager javaTrust = trustManager(null);
            KeyStore windowsRoots = KeyStore.getInstance("Windows-ROOT");
            windowsRoots.load(null, null);
            X509TrustManager windowsTrust = trustManager(windowsRoots);

            X509TrustManager combinedTrust = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType)
                        throws CertificateException {
                    javaTrust.checkClientTrusted(chain, authType);
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType)
                        throws CertificateException {
                    try {
                        javaTrust.checkServerTrusted(chain, authType);
                    } catch (CertificateException javaFailure) {
                        windowsTrust.checkServerTrusted(chain, authType);
                    }
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    X509Certificate[] javaIssuers = javaTrust.getAcceptedIssuers();
                    X509Certificate[] windowsIssuers = windowsTrust.getAcceptedIssuers();
                    X509Certificate[] combined =
                            Arrays.copyOf(javaIssuers, javaIssuers.length + windowsIssuers.length);
                    System.arraycopy(windowsIssuers, 0, combined, javaIssuers.length,
                            windowsIssuers.length);
                    return combined;
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{combinedTrust}, new SecureRandom());
            builder.sslContext(sslContext);
            log.info("Dialog SMS client is using Java and Windows trusted certificates");
        } catch (Exception exception) {
            log.warn("Unable to load Windows trusted certificates; using Java defaults: {}",
                    exception.getMessage());
        }
        return builder.build();
    }

    private X509TrustManager trustManager(KeyStore keyStore) throws Exception {
        TrustManagerFactory factory =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init(keyStore);
        return Arrays.stream(factory.getTrustManagers())
                .filter(X509TrustManager.class::isInstance)
                .map(X509TrustManager.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No X509 trust manager is available"));
    }
}
