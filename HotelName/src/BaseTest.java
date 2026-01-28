import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

public class BaseTest {

    protected WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();

        driver.get("https://claude.ai/public/artifacts/1e02a9a5-4f20-4f19-a7ba-6c3f16c6eab9");

        handleCookies();
    }

    // 🔹 Cookie handler
    private void handleCookies() {
        try {
            driver.findElement(By.xpath("//button[normalize-space()='Accept All Cookies']")).click();
        } catch (Exception e) {
            // Cookie popup not shown
        }
    }

	/*
	 * @AfterEach void tearDown() { if (driver != null) { // driver.quit(); } }
	 */

    // =========================================================
    // ✅ FIXED DELAYED BUTTON FLOW (NO wait.until USED)
    // =========================================================
    @Test
    void delayedButtonFlow() {

        //driver.findElement(By.xpath("//button[text()='Timing Challenges']")).click();
        driver.findElement(By.xpath("//button[@data-testid='start-process']")).click();
      //button[@data-testid='start-process']

        WebElement confirmButton = driver.findElement(
                By.xpath("//button[text()='Confirm Action']")
        );

        // 🔑 Poll until button becomes ENABLED
        long endTime = System.currentTimeMillis() + 10000; // max 10 sec

        while (!confirmButton.isEnabled()) {
            if (System.currentTimeMillis() > endTime) {
                throw new RuntimeException("Confirm Action button not enabled in time");
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        confirmButton.click();

        WebElement successMsg = driver.findElement(
                By.xpath("//*[contains(text(),'Success')]")
        );

        assertTrue(successMsg.isDisplayed());
    }

    // =========================================================
    // LAZY LOADED LIST
    // =========================================================
    @Test
    void loadAndVerifyListItems() {

        driver.findElement(By.xpath("//button[text()='Timing Challenges']")).click();

        WebElement loadMore = driver.findElement(By.xpath("//button[text()='Load More Items']"));

        for (int i = 0; i < 3; i++) {
            int currentCount = driver.findElements(By.cssSelector(".list-item")).size();
            loadMore.click();

            while (driver.findElements(By.cssSelector(".list-item")).size() == currentCount) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        List<WebElement> items = driver.findElements(By.cssSelector(".list-item"));
        assertEquals(15, items.size());

        boolean hasActive = items.stream().anyMatch(i -> i.getText().contains("active"));
        boolean hasPending = items.stream().anyMatch(i -> i.getText().contains("pending"));

        assertTrue(hasActive);
        assertTrue(hasPending);
    }

    // =========================================================
    // DYNAMIC ID SELECTION
    // =========================================================
    @Test
    void dynamicIdSelection() {

        driver.findElement(By.xpath("//button[text()='Flaky Selectors']")).click();
        driver.findElement(By.xpath("//button[text()='Regenerate All IDs']")).click();

        WebElement betaItem = driver.findElement(By.xpath("//*[text()='Beta']"));
        betaItem.click();

        WebElement selected = driver.findElement(
                By.xpath("//*[contains(@class,'selected') and text()='Beta']")
        );

        assertTrue(selected.isDisplayed());
    }

    // =========================================================
    // CONDITIONAL LOGIN FLOW
    // =========================================================
    @Test
    void conditionalLoginFlow() {

        driver.findElement(By.xpath("//button[text()='Flaky Selectors']")).click();
        driver.findElement(By.xpath("//button[text()='Admin User']")).click();

        WebElement adminPanel = driver.findElement(By.xpath("//*[text()='Admin Panel']"));
        assertTrue(adminPanel.isDisplayed());

        driver.findElement(By.xpath("//button[text()='Logout']")).click();
        driver.findElement(By.xpath("//button[text()='Standard User']")).click();

        WebElement standardPanel = driver.findElement(By.xpath("//*[text()='Standard Panel']"));
        assertTrue(standardPanel.isDisplayed());
    }

    // =========================================================
    // MODAL CONFIRMATION FLOW
    // =========================================================
    @Test
    void modalConfirmationFlow() {

        driver.findElement(By.xpath("//button[text()='Responsive']")).click();
        driver.findElement(By.xpath("//button[text()='Open Modal']")).click();

        WebElement primaryModal = driver.findElement(By.cssSelector(".modal"));
        primaryModal.findElement(By.xpath(".//button[text()='Show Details']")).click();

        WebElement nestedModal = driver.findElement(By.cssSelector(".modal.nested"));
        nestedModal.findElement(By.xpath(".//button[text()='Confirm']")).click();

        WebElement result = driver.findElement(By.xpath("//*[text()='confirmed']"));
        assertTrue(result.isDisplayed());
    }
}
