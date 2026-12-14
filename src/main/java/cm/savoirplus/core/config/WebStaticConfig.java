package cm.savoirplus.core.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

/**
 * Active la génération d'en-têtes ETag sur les ressources statiques
 * en complément du versionnement par contenu et du cache long configurés dans application.properties.
 */
@Configuration
public class WebStaticConfig {

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> staticEtagFilter() {
        ShallowEtagHeaderFilter filter = new ShallowEtagHeaderFilter();
        filter.setWriteWeakETag(true);
        FilterRegistrationBean<ShallowEtagHeaderFilter> registration =
                new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/css/*", "/js/*", "/icons/*", "/vendor/*");
        return registration;
    }
}
