package in.sj.secureauth.service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private static final long WINDOW_DURATION_SECONDS = 60;

    private final ConcurrentHashMap<String, RateLimitEntry> requestCounts =
            new ConcurrentHashMap<>();

    // Check whether a request is allowed
    public boolean isAllowed(
            String clientIp,
            String endpoint,
            int maxRequests) {

        String key = endpoint + ":" + clientIp;

        long currentTime = Instant.now().getEpochSecond();

        requestCounts.compute(key, (requestKey, entry) -> {

            // First request or previous time window expired
            if (entry == null ||
                    currentTime - entry.getWindowStart()
                            >= WINDOW_DURATION_SECONDS) {

                return new RateLimitEntry(currentTime, 1);
            }

            // Increase request count
            entry.incrementRequestCount();

            return entry;
        });

        RateLimitEntry entry = requestCounts.get(key);

        return entry != null
                && entry.getRequestCount() <= maxRequests;
    }

    // Store request information
    private static class RateLimitEntry {

        private final long windowStart;

        private int requestCount;

        public RateLimitEntry(
                long windowStart,
                int requestCount) {

            this.windowStart = windowStart;
            this.requestCount = requestCount;
        }

        public long getWindowStart() {
            return windowStart;
        }

        public int getRequestCount() {
            return requestCount;
        }

        public void incrementRequestCount() {
            requestCount++;
        }
    }
}