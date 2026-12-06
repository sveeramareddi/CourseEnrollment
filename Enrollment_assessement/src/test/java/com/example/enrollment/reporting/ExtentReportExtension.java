package com.example.enrollment.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ExtentReportExtension implements BeforeAllCallback, BeforeEachCallback,
        AfterEachCallback, AfterAllCallback, TestWatcher {

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    public static void step(String message) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    public static void finalState(int capacity, int enrollmentCount,
                                   Object enrolled, Object waitlist) {
        step("Final state - Capacity: " + capacity
                + "; Enrolled: " + enrollmentCount
                + "; Enrolled IDs: " + enrolled
                + "; Waitlist IDs: " + waitlist);
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        Path directory = Paths.get("target", "extent-reports");
        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create Extent report directory", exception);
        }

        ExtentSparkReporter spark = new ExtentSparkReporter(
                directory.resolve("course-registration-report.html").toString());
        spark.config().setDocumentTitle("Course Registration Test Report");
        spark.config().setReportName("Enrollment, Waitlist and FIFO Assessment");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setEncoding("UTF-8");

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);
        extentReports.setSystemInfo("Application", "Course Registration Waitlist");
        extentReports.setSystemInfo("Course", "CS201 - Data Structures");
        extentReports.setSystemInfo("Prerequisite", "CS101 - Introduction to Programming");
        extentReports.setSystemInfo("Capacity", "2");
        extentReports.setSystemInfo("Framework", "JUnit 5 + Maven Surefire");
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        String methodName = context.getRequiredTestMethod().getName();
        String testName = humanize(methodName);

        ExtentTest test = extentReports.createTest(testName);
        test.assignCategory("Course Registration");
        test.log(Status.INFO, "Step 1 - Create a fresh CourseRegistrationService with capacity 2.");
        test.log(Status.INFO, "Step 2 - Register the learner fixtures for this test.");
        test.log(Status.INFO, "Step 3 - Execute the scenario: " + testName + ".");
        test.log(Status.INFO, "Step 4 - Verify status and final enrolled/waitlist state.");
        currentTest.set(test);
    }

    @Override
    public void afterEach(ExtensionContext context) {
    }

    @Override
    public void afterAll(ExtensionContext context) {
        extentReports.flush();
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.PASS, "PASS - All assertions passed for " + context.getDisplayName());
            currentTest.remove();
        }
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.FAIL, "FAIL - " + context.getDisplayName());
            test.log(Status.FAIL, cause);
            currentTest.remove();
        }
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.SKIP, "SKIPPED - " + context.getDisplayName());
            currentTest.remove();
        }
    }

    private static String humanize(String methodName) {
        String spaced = methodName.replaceAll("([a-z0-9])([A-Z])", "$1 $2");
        return spaced.substring(0, 1).toUpperCase() + spaced.substring(1);
    }
}
