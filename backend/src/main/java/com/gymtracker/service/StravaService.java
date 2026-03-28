package com.gymtracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymtracker.dto.StravaSyncResponse;
import com.gymtracker.model.StravaActivity;
import com.gymtracker.model.User;
import com.gymtracker.repository.StravaActivityRepository;
import com.gymtracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StravaService {

    private static final String TOKEN_URL = "https://www.strava.com/oauth/token";
    private static final String ACTIVITIES_URL = "https://www.strava.com/api/v3/athlete/activities";

    private final UserRepository userRepository;
    private final StravaActivityRepository stravaActivityRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.strava.client-id}")
    private String clientId;

    @Value("${app.strava.client-secret}")
    private String clientSecret;

    @Value("${app.strava.redirect-uri}")
    private String redirectUri;

    public String getAuthUrl(Long userId) {
        requireStravaConfigured();
        String enc = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        return "https://www.strava.com/oauth/authorize?client_id="
                + clientId
                + "&response_type=code&redirect_uri="
                + enc
                + "&scope=activity:read_all&state="
                + userId;
    }

    @Transactional
    public Map<String, Object> exchangeCode(Long userId, String code) {
        requireStravaConfigured();
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("grant_type", "authorization_code");
        body.add("redirect_uri", redirectUri);
        JsonNode root = postToken(body);
        applyTokenResponse(user, root);
        userRepository.save(user);
        return Map.of("connected", true, "athleteId", user.getStravaAthleteId());
    }

    private void applyTokenResponse(User user, JsonNode root) {
        user.setStravaAccessToken(root.path("access_token").asText(null));
        user.setStravaRefreshToken(root.path("refresh_token").asText(null));
        if (root.hasNonNull("expires_at")) {
            long exp = root.path("expires_at").asLong();
            user.setStravaTokenExpiresAt(LocalDateTime.ofInstant(Instant.ofEpochSecond(exp), ZoneId.systemDefault()));
        }
        JsonNode athlete = root.path("athlete");
        if (athlete != null && athlete.hasNonNull("id")) {
            user.setStravaAthleteId(athlete.path("id").asLong());
        }
    }

    @Transactional
    public StravaSyncResponse syncActivities(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        if (user.getStravaAccessToken() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Strava not connected");
        }
        ensureValidToken(user);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(user.getStravaAccessToken());
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = ACTIVITIES_URL + "?per_page=50";
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Strava API error");
        }
        List<StravaSyncResponse.StravaActivityDto> synced = new ArrayList<>();
        int count = 0;
        try {
            JsonNode arr = objectMapper.readTree(resp.getBody());
            if (!arr.isArray()) {
                throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Unexpected Strava response");
            }
            for (JsonNode node : arr) {
                long sid = node.path("id").asLong();
                if (stravaActivityRepository.findByStravaId(sid).isPresent()) {
                    continue;
                }
                StravaActivity a = StravaActivity.builder()
                        .userId(userId)
                        .stravaId(sid)
                        .activityType(text(node, "type"))
                        .name(text(node, "name"))
                        .distanceMeters(decimal(node, "distance"))
                        .movingTimeSeconds(node.path("moving_time").isNull() || !node.path("moving_time").isNumber()
                                ? null
                                : node.path("moving_time").asInt())
                        .averageSpeed(decimal(node, "average_speed"))
                        .averageHeartrate(decimal(node, "average_heartrate"))
                        .startDate(parseStartDate(node.path("start_date").asText(null)))
                        .build();
                stravaActivityRepository.save(a);
                count++;
                synced.add(new StravaSyncResponse.StravaActivityDto(
                        sid, a.getName(), a.getDistanceMeters(), a.getMovingTimeSeconds(), a.getStartDate()));
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Failed to parse Strava activities", e);
        }
        return new StravaSyncResponse(count, synced);
    }

    private static LocalDateTime parseStartDate(String iso) {
        if (iso == null) {
            return null;
        }
        try {
            return LocalDateTime.ofInstant(Instant.parse(iso), ZoneId.systemDefault());
        } catch (Exception e) {
            return null;
        }
    }

    private static String text(JsonNode n, String field) {
        JsonNode v = n.path(field);
        return v.isMissingNode() || v.isNull() ? null : v.asText();
    }

    private static BigDecimal decimal(JsonNode n, String field) {
        JsonNode v = n.path(field);
        if (v.isMissingNode() || v.isNull() || !v.isNumber()) {
            return null;
        }
        return BigDecimal.valueOf(v.asDouble()).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public void ensureValidToken(User user) {
        if (user.getStravaTokenExpiresAt() != null
                && user.getStravaTokenExpiresAt().isBefore(LocalDateTime.now().plusMinutes(5))) {
            refreshToken(user);
        }
    }

    @Transactional
    public void refreshToken(User user) {
        requireStravaConfigured();
        if (user.getStravaRefreshToken() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Strava refresh token missing");
        }
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("refresh_token", user.getStravaRefreshToken());
        body.add("grant_type", "refresh_token");
        JsonNode root = postToken(body);
        applyTokenResponse(user, root);
        userRepository.save(user);
    }

    private JsonNode postToken(MultiValueMap<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(TOKEN_URL, entity, String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Strava token exchange failed");
        }
        try {
            return objectMapper.readTree(resp.getBody());
        } catch (Exception e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Invalid token response", e);
        }
    }

    private void requireStravaConfigured() {
        if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Strava OAuth is not configured");
        }
    }

    @Transactional(readOnly = true)
    public Page<StravaActivity> getActivities(Long userId, Pageable pageable) {
        return stravaActivityRepository.findByUserIdOrderByStartDateDesc(userId, pageable);
    }
}
