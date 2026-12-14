package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.repository.LessonRepository;
import cm.savoirplus.core.repository.UserRepository;
import cm.savoirplus.core.seed.DemoDataLoader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"dev", "test"})
class DemoDataLoaderTest {

    @Autowired
    private DemoDataLoader demoDataLoader;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void runningDemoDataLoaderTwiceCreatesNoDuplicates() {
        long lessonsAfterFirst = lessonRepository.count();
        long publishedCount = lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getStatus() == LessonStatus.PUBLISHED)
                .count();
        long draftCount = lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getStatus() == LessonStatus.DRAFT)
                .count();

        assertThat(publishedCount).isGreaterThanOrEqualTo(10);
        assertThat(draftCount).isGreaterThanOrEqualTo(2);
        assertThat(userRepository.existsByEmailIgnoreCase("admin@savoirplus.test")).isTrue();
        assertThat(userRepository.existsByEmailIgnoreCase("eleve@savoirplus.test")).isTrue();

        demoDataLoader.run(new DefaultApplicationArguments());

        assertThat(lessonRepository.count()).isEqualTo(lessonsAfterFirst);
    }
}
