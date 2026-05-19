package cz.mendelu.ea.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import java.time.Duration;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class RateLimitingService {

  private PrincipalFactory principalFactory;
  private final Bucket freeBucket = createBucket(PricingPlan.BASIC);
  private final Map<String, Bucket> userBuckets = new ConcurrentHashMap<>();
  private final Map<String, AnalyticsWindow> analyticsBurstTracker = new ConcurrentHashMap<>();

  public RateLimitingService(PrincipalFactory principalFactory) {
    this.principalFactory = principalFactory;
  }

  public boolean tryConsumeAnalytics(Jwt jwt, String endpointKey) {
    String username = (jwt == null) ? "anonymous" : jwt.getClaim("preferred_username");
    long now = System.currentTimeMillis();
    AnalyticsWindow window = analyticsBurstTracker.get(username);

    if (window != null
        && (now - window.startTime) < 45000
        && !window.seenEndpoints.contains(endpointKey)) {
      window.seenEndpoints.add(endpointKey);
      return true;
    }

    Bucket bucket = resolveBucket(jwt);
    boolean allowed = bucket.tryConsume(1);

    if (allowed) {
      AnalyticsWindow newWindow = new AnalyticsWindow(now);
      newWindow.seenEndpoints.add(endpointKey);
      analyticsBurstTracker.put(username, newWindow);
    }

    return allowed;
  }

  public Bucket resolveBucket(Jwt jwt) {
    if (jwt == null) {
      return freeBucket;
    }

    Principal principal = principalFactory.of(jwt);

    return userBuckets.computeIfAbsent(
        principal.getUsername(), p -> createBucket(principal.getPricingPlan()));
  }

  private Bucket createBucket(PricingPlan pricingPlan) {
    var limit =
        Bandwidth.classic(
            pricingPlan.getRateLimit(),
            Refill.intervally(pricingPlan.getRateLimit(), Duration.ofSeconds(60)));
    return Bucket.builder().addLimit(limit).build();
  }

  private static class AnalyticsWindow {
    long startTime;
    Set<String> seenEndpoints = new HashSet<>();

    AnalyticsWindow(long startTime) {
      this.startTime = startTime;
    }
  }
}
