package com.arthurfrantz.qa.hooks;

import com.arthurfrantz.qa.core.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class Hooks {

    @Before
    public void setUp() {
        DriverFactory.getDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverFactory.getDriver();
        try {
            if (scenario.isFailed() && driver instanceof TakesScreenshot takesScreenshot) {
                byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
                String safeName = scenario.getName()
                    .replaceAll("[^a-zA-Z0-9-_]", "_")
                    .replaceAll("_+", "_");
                scenario.attach(screenshot, "image/png", safeName + ".png");
                saveScreenshotToDisk(safeName, screenshot);
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }

    private void saveScreenshotToDisk(String safeName, byte[] screenshot) {
        try {
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Files.write(dir.resolve(safeName + ".png"), screenshot);
        } catch (IOException ignored) {
            // Falha ao gravar arquivo local nao deve mascarar a assercao original
        }
    }
}
