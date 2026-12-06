package com.niranjankagri.cucumberdemo.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.niranjankagri.cucumberdemo.utils.Config;
import com.niranjankagri.cucumberdemo.utils.DriverManager;

/**
 * Page object of the Pattern Shop sign-in page and what the browser shows after a login
 * attempt. Pattern Shop is my own demo shop (github.com/niranjankagri/pattern-shop-demo-app);
 * every element a test needs has a data-testid, so the locators do not depend on layout.
 *
 * Holds the locators and page actions; the step definitions (ExampleStpDef) only call
 * these methods and keep the assertions.
 */
public class ShopLoginPage {

	// Locators
	private static final By USERNAME = By.cssSelector("[data-testid='username']");
	private static final By PASSWORD = By.cssSelector("[data-testid='password']");
	private static final By LOGIN_BUTTON = By.cssSelector("[data-testid='login-button']");
	// The whole page, to check which text it shows after the login
	private static final By BODY = By.tagName("body");

	/** Opens the sign-in page (shopUrl from config.properties). */
	public void open() {
		DriverManager.getDriver().get(Config.get("shopUrl"));
	}

	/**
	 * Types a user name and password into the login form.
	 *
	 * @param username a Pattern Shop demo user, e.g. standard_user
	 * @param password its password
	 */
	public void enterCredentials(String username, String password) {
		DriverManager.waitFor(USERNAME).sendKeys(username);
		DriverManager.waitFor(PASSWORD).sendKeys(password);
	}

	/** Submits the login form. */
	public void clickLogin() {
		DriverManager.waitFor(LOGIN_BUTTON).click();
	}

	/**
	 * Waits until the page contains the text, up to waitSeconds from config.properties
	 * (slow_user is slow on purpose). The login replaces the page, so the body found in one
	 * poll can be gone when its text is read; that poll is ignored and the next one looks again.
	 * Chrome reports a gone body either as a stale element or as the inspector error "Node with
	 * given id does not belong to the document"; both count as "not there yet". Any other
	 * driver error still fails at once.
	 *
	 * @param expected text the page must show
	 * @throws org.openqa.selenium.TimeoutException when the text does not appear in time
	 */
	public void waitForText(String expected) {
		WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(),
				Duration.ofSeconds(Long.parseLong(Config.get("waitSeconds"))));
		wait.ignoring(StaleElementReferenceException.class).until(d -> {
			try {
				return d.findElement(BODY).getText().contains(expected);
			} catch (StaleElementReferenceException e) {
				throw e;
			} catch (WebDriverException e) {
				if (isDetachedNode(e)) {
					return false; // the body was replaced mid-poll; look again
				}
				throw e;
			}
		});
	}

	/**
	 * @param e an error from the driver
	 * @return boolean true when Chrome says the element left the page (same meaning as stale)
	 */
	static boolean isDetachedNode(WebDriverException e) {
		String message = e.getMessage();
		return message != null && message.contains("does not belong to the document");
	}

	/**
	 * @return String all text the page shows now, for a clear failure message
	 */
	public String pageText() {
		return DriverManager.getDriver().findElement(BODY).getText();
	}
}
