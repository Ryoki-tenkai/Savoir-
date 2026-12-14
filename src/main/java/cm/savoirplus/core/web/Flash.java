package cm.savoirplus.core.web;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Utilitaire de messages flash affichés après une redirection (PRG).
 */
public final class Flash {

    public static final String SUCCESS_ATTR = "flashSuccess";
    public static final String ERROR_ATTR = "flashError";

    private Flash() {
    }

    public static void success(RedirectAttributes redirectAttributes, String messageKey) {
        redirectAttributes.addFlashAttribute(SUCCESS_ATTR, messageKey);
    }

    public static void error(RedirectAttributes redirectAttributes, String messageKey) {
        redirectAttributes.addFlashAttribute(ERROR_ATTR, messageKey);
    }
}
