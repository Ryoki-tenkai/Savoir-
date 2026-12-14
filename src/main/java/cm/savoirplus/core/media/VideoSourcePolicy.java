package cm.savoirplus.core.media;

import cm.savoirplus.core.model.VideoType;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Valide les sources vidéo afin d'empêcher l'intégration d'hôtes non approuvés
 * ou de schémas dangereux (ex. javascript:, data:).
 */
@Component
public class VideoSourcePolicy {

    private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of(".mp4", ".webm");
    private final Set<String> allowedHosts;

    public VideoSourcePolicy(VideoSourceProperties properties) {
        this.allowedHosts = properties.allowedEmbedHosts().stream()
                .map(host -> host.trim().toLowerCase(Locale.ROOT))
                .filter(host -> !host.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isAllowed(VideoType type, String source) {
        if (type == null || source == null || source.isBlank()) {
            return false;
        }
        String trimmed = source.trim();
        return switch (type) {
            case EMBED -> isAllowedEmbedUrl(trimmed);
            case FILE -> isAllowedLocalFile(trimmed);
        };
    }

    public List<String> getAllowedEmbedOriginsForCsp() {
        return allowedHosts.stream()
                .sorted()
                .map(host -> "https://" + host)
                .toList();
    }

    private boolean isAllowedEmbedUrl(String source) {
        URI uri;
        try {
            uri = URI.create(source);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        String host = uri.getHost();
        if (host == null) {
            return false;
        }
        String normalizedHost = host.toLowerCase(Locale.ROOT);
        return allowedHosts.stream().anyMatch(allowed ->
                normalizedHost.equals(allowed) || normalizedHost.endsWith("." + allowed));
    }

    private boolean isAllowedLocalFile(String source) {
        if (source.contains("..") || source.contains("\\")) {
            return false;
        }
        if (!source.startsWith("/media/videos/")) {
            return false;
        }
        String lower = source.toLowerCase(Locale.ROOT);
        return ALLOWED_FILE_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }
}
