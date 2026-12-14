package cm.savoirplus.core.media;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriétés de configuration listant les hôtes autorisés pour les vidéos intégrées.
 */
@ConfigurationProperties(prefix = "savoirplus.video")
public record VideoSourceProperties(List<String> allowedEmbedHosts) {

    public VideoSourceProperties {
        allowedEmbedHosts = allowedEmbedHosts == null ? List.of() : List.copyOf(allowedEmbedHosts);
    }
}
