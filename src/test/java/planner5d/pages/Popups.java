package planner5d.pages;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Popups {
    private static final Logger LOG = LoggerFactory.getLogger(Popups.class);
    private static final String COOKIE_BANNER_ACCEPT = "#onetrust-accept-btn-handler";
    private static final String MODAL_CLOSE = "div.modal-card:visible button.close:visible";
    private static final String CLOSE_VISIBLE_MODAL_JS = """
            () => [...document.querySelectorAll('div.modal-card button.close')]
                .filter(button => button.getClientRects().length > 0)
                .forEach(button => button.click())
            """;
    private static final String SHORTCUTS_CLOSE = ".shortcuts-onboarding.is-active .js-modal-close";

    private Popups() {
    }

    public static void closeAutomatically(Page page) {
        closeWhenShown(page, "cookie banner", COOKIE_BANNER_ACCEPT);
        closeWhenShown(page, "modal window (PRO trial offer)", MODAL_CLOSE);
        closeWhenShown(page, "editor shortcuts tips", SHORTCUTS_CLOSE);
    }

    public static boolean isModalShown(Page page) {
        return page.locator(MODAL_CLOSE).first().isVisible();
    }

    public static void closeModal(Page page) {
        page.evaluate(CLOSE_VISIBLE_MODAL_JS);
    }

    private static void closeWhenShown(Page page, String name, String closeButton) {
        page.addLocatorHandler(page.locator(closeButton).first(), button -> {
            LOG.info("Closing {}", name);
            button.dispatchEvent("click");
        });
    }
}
