package ch.so.agi.datenportal.catalog.database;

import java.util.Map;
import java.util.Objects;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StackCatalogIT {
    @Test
    void rendersMetadataFromTheRealAdminAndKeepsUnstagedDownloadsOut() {
        String gateway = Objects.requireNonNull(System.getenv("DI_TEST_GATEWAY"));
        try (var playwright = Playwright.create(new Playwright.CreateOptions()
                     .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_GC", "1")));
             var browser = playwright.chromium().launch()) {
            var page = browser.newPage();
            assertEquals(200, page.navigate(gateway + "/datasets?q=Browserangebot").status());
            var result = page.locator("a[href='/datasets/s1f-browser']").first();
            assertTrue(result.isVisible());
            result.click();
            assertTrue(page.locator("main").innerText().contains("S1 Browserangebot"));
            assertEquals(0, page.locator("main a[href^='/downloads/']").count());
            assertTrue(page.locator("main").innerText().contains("Browserkontakt"));
            assertEquals(200, page.navigate(gateway + "/datasets/s1f-browser/structure-quality-origin").status());
            assertEquals("Struktur, Qualität und Herkunft", page.locator("main h1").innerText());
        }
    }
}
