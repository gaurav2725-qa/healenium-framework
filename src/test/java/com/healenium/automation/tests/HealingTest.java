package com.healenium.automation.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.net.URL;

public class HealingTest {

    // hlm-proxy sits in front of the Selenium Grid
    private static final String HEALENIUM_PROXY = "http://localhost:8085";

    // The browser runs inside Docker, so it reaches the host via this name
    private static final String PAGE_URL = System.getenv().getOrDefault(
            "HEALENIUM_PAGE_URL",
            "http://host.docker.internal:9000/login.html");

    private WebDriver driver;

    @BeforeMethod
    public void setUp() throws Exception {
        ChromeOptions options = new ChromeOptions();
        driver = new RemoteWebDriver(new URL(HEALENIUM_PROXY), options);
        driver.get(PAGE_URL);
    }

    @Test
    public void testLoginFormFields() {
        // Same locators every run. After the page changes in v2,
        // Healenium resolves them via the stored DOM fingerprint.
        WebElement username = driver.findElement(By.id("username"));
        username.sendKeys("tomsmith");

        WebElement password = driver.findElement(By.id("password"));
        password.sendKeys("SuperSecretPassword!");

        driver.findElement(By.id("login-btn")).click();

        Assert.assertEquals(username.getAttribute("value"), "tomsmith");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}