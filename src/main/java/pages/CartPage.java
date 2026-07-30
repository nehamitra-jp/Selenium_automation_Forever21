package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;
import java.util.function.Function;

public class CartPage {

    private final WebDriver driver;
    private final JavascriptExecutor js;

    private static final String CART_HOST_ID = "upCart";
    private static final String CHECKOUT_BTN_SELECTOR = "a.upcart-checkout-button";
    private static final int MAX_RETRIES = 3;
    private static final int STABILITY_POLL_MS = 150;
    private static final int STABILITY_CHECKS_REQUIRED = 3;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
    }

    /**
     * Clicks the Shopify checkout button that lives inside the open shadow DOM
     * of #upCart, waiting out the cart's render + animation race conditions,
     * and verifies real navigation before returning control.
     */
    public CheckoutPage clickCheckout() {
        String originalUrl = driver.getCurrentUrl();
        boolean navigated = false;
        Exception lastError = null;

        for (int attempt = 1; attempt <= MAX_RETRIES && !navigated; attempt++) {
            try {
                waitForShadowRootPopulated();
                waitForCheckoutButtonGeometryStable();
                boolean clicked = safeShadowClick();

                if (clicked) {
                    navigated = waitForCheckoutNavigation(originalUrl);
                }

                if (!navigated) {
                    System.out.println("[CartPage] Attempt " + attempt
                            + " did not reach checkout. Retrying...");
                    Thread.sleep(400);
                }
            } catch (StaleElementReferenceException | JavascriptException | TimeoutException e) {
                lastError = e;
                System.out.println("[CartPage] Transient error on attempt " + attempt
                        + ": " + e.getMessage());
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }

        if (!navigated) {
            throw new RuntimeException(
                    "CartPage.clickCheckout(): failed to reach Shopify checkout after "
                            + MAX_RETRIES + " attempts.", lastError);
        }

        return new CheckoutPage(driver);
    }

    // ---------- internals ----------

    /** Waits until the shadow root exists AND actually contains the checkout anchor. */
    private void waitForShadowRootPopulated() {
        new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(15))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class)
                .until((Function<WebDriver, Boolean>) d -> {
                    Object result = js.executeScript(
                            "const host = document.getElementById(arguments[0]);" +
                            "if (!host || !host.shadowRoot) return false;" +
                            "return host.shadowRoot.querySelector(arguments[1]) !== null;",
                            CART_HOST_ID, CHECKOUT_BTN_SELECTOR);
                    return Boolean.TRUE.equals(result);
                });
    }

    /**
     * Polls the button's bounding rect until it stops changing across
     * consecutive checks — i.e. the open animation has actually finished —
     * instead of relying on a fixed sleep.
     */
    private void waitForCheckoutButtonGeometryStable() {
        Rect previous = null;
        int stableCount = 0;
        long deadline = System.currentTimeMillis() + 8000;

        while (System.currentTimeMillis() < deadline && stableCount < STABILITY_CHECKS_REQUIRED) {
            Rect current = getCheckoutButtonRect();

            if (current != null && current.w > 0 && current.h > 0) {
                stableCount = (previous != null && previous.equalsApprox(current)) ? stableCount + 1 : 0;
                previous = current;
            } else {
                stableCount = 0;
            }

            try {
                Thread.sleep(STABILITY_POLL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (stableCount < STABILITY_CHECKS_REQUIRED) {
            throw new TimeoutException(
                    "Checkout button geometry never stabilized — cart drawer likely still animating.");
        }
    }

    @SuppressWarnings("unchecked")
    private Rect getCheckoutButtonRect() {
        Object result = js.executeScript(
                "const host = document.getElementById(arguments[0]);" +
                "if (!host || !host.shadowRoot) return null;" +
                "const btn = host.shadowRoot.querySelector(arguments[1]);" +
                "if (!btn) return null;" +
                "const r = btn.getBoundingClientRect();" +
                "const style = window.getComputedStyle(btn);" +
                "if (style.visibility === 'hidden' || style.display === 'none' " +
                "    || style.pointerEvents === 'none') return null;" +
                "return {x: r.x, y: r.y, w: r.width, h: r.height};",
                CART_HOST_ID, CHECKOUT_BTN_SELECTOR);

        if (result == null) return null;
        Map<String, Object> map = (Map<String, Object>) result;
        return new Rect(
                ((Number) map.get("x")).doubleValue(),
                ((Number) map.get("y")).doubleValue(),
                ((Number) map.get("w")).doubleValue(),
                ((Number) map.get("h")).doubleValue());
    }

    /**
     * Clicks the button via a genuine DOM .click() call inside the shadow root
     * (not coordinate-based), scrolling it into view first. This is done
     * immediately after the geometry check to minimize the re-render gap.
     */
    private boolean safeShadowClick() {
        Object result = js.executeScript(
                "try {" +
                "  const host = document.getElementById(arguments[0]);" +
                "  if (!host || !host.shadowRoot) return false;" +
                "  const btn = host.shadowRoot.querySelector(arguments[1]);" +
                "  if (!btn) return false;" +
                "  btn.scrollIntoView({block:'center'});" +
                "  btn.click();" +
                "  return true;" +
                "} catch (e) { return false; }",
                CART_HOST_ID, CHECKOUT_BTN_SELECTOR);
        return Boolean.TRUE.equals(result);
    }

    /** The only real proof the click "worked" — actual navigation to the checkout domain/path. */
    private boolean waitForCheckoutNavigation(String originalUrl) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> {
                        String current = d.getCurrentUrl();
                        return current != null
                                && !current.equals(originalUrl)
                                && current.contains("checkout");
                    });
        } catch (TimeoutException e) {
            return false;
        }
    }

    private static class Rect {
        final double x, y, w, h;
        Rect(double x, double y, double w, double h) {
            this.x = x; this.y = y; this.w = w; this.h = h;
        }
        boolean equalsApprox(Rect other) {
            double tol = 0.5;
            return Math.abs(x - other.x) < tol && Math.abs(y - other.y) < tol
                    && Math.abs(w - other.w) < tol && Math.abs(h - other.h) < tol;
        }
    }
}