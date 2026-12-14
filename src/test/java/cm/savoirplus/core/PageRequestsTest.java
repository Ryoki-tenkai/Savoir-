package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.core.web.PageRequests;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

class PageRequestsTest {

    @Test
    void enforcesDefaultAndMaximumPageSize() {
        Pageable defaultPage = PageRequests.defaultPage(0);
        assertThat(defaultPage.getPageSize()).isEqualTo(12);

        Pageable clamped = PageRequests.of(-1, 200);
        assertThat(clamped.getPageNumber()).isEqualTo(0);
        assertThat(clamped.getPageSize()).isEqualTo(50);
    }
}
