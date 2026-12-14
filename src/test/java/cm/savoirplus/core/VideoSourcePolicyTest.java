package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.core.media.VideoSourcePolicy;
import cm.savoirplus.core.media.VideoSourceProperties;
import cm.savoirplus.core.model.VideoType;
import java.util.List;
import org.junit.jupiter.api.Test;

class VideoSourcePolicyTest {

    private final VideoSourcePolicy policy =
            new VideoSourcePolicy(new VideoSourceProperties(List.of("youtube-nocookie.com", "player.vimeo.com")));

    @Test
    void allowsWhitelistedHttpsEmbedAndLocalVideoFiles() {
        assertThat(policy.isAllowed(VideoType.EMBED, "https://www.youtube-nocookie.com/embed/abc123")).isTrue();
        assertThat(policy.isAllowed(VideoType.EMBED, "https://player.vimeo.com/video/123456")).isTrue();
        assertThat(policy.isAllowed(VideoType.FILE, "/media/videos/lecon-1.mp4")).isTrue();
    }

    @Test
    void rejectsUntrustedHostsInsecureHttpAndTraversalPaths() {
        assertThat(policy.isAllowed(VideoType.EMBED, "https://site-inconnu.example/embed/1")).isFalse();
        assertThat(policy.isAllowed(VideoType.EMBED, "http://player.vimeo.com/video/123")).isFalse();
        assertThat(policy.isAllowed(VideoType.EMBED, "javascript:alert(1)")).isFalse();
        assertThat(policy.isAllowed(VideoType.FILE, "/media/videos/../secret.mp4")).isFalse();
    }
}
