package org.example.framework.pages;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PageFactory {
    private static final Logger LOG = LoggerFactory.getLogger(PageFactory.class);
    private final Page page;

    public PageFactory(Page page) {
        this.page = page;
    }

    public <T extends BasePage> T createPage(Class<T> clazz) {
        try {
            LOG.info("Creating page {}", clazz.getSimpleName());
            return clazz.getConstructor(Page.class).newInstance(page);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create page: " + clazz.getSimpleName(), e);
        }
    }
}
