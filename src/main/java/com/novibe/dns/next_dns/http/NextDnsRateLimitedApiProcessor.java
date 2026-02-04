package com.novibe.dns.next_dns.http;

import com.novibe.common.util.Log;

import java.util.List;
import java.util.function.Consumer;

public class NextDnsRateLimitedApiProcessor {

    private static final long DELAY_BETWEEN_REQUESTS_MS = 5000;  // 5 секунд между запросами
    private static final long RATE_LIMIT_WAIT_MS = 60000;         // 60 секунд при 429

    private NextDnsRateLimitedApiProcessor() {
        // static utility class
    }

    public static <T> void callApi(List<T> items, Consumer<T> apiCall) {
        for (T item : items) {
            boolean success = false;

            while (!success) {
                try {
                    apiCall.accept(item);
                    success = true;

                    Thread.sleep(DELAY_BETWEEN_REQUESTS_MS); // задержка между запросами

                } catch (NextDnsClient.RateLimitException e) {
                    Log.warning("NextDNS rate limit reached. Waiting %d seconds...".formatted(RATE_LIMIT_WAIT_MS / 1000));
                    try {
                        Thread.sleep(RATE_LIMIT_WAIT_MS);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (Exception ex) {
                    Log.error("NextDNS API call failed: %s".formatted(ex.getMessage()));
                    success = true; // пропускаем ошибку и идём дальше
                }
            }
        }
    }
}
