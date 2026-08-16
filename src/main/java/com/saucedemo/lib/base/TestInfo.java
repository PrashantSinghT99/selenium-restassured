package com.saucedemo.lib.base;

import org.testng.ITestContext;
import org.testng.ITestResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Collects and formats test execution information for reporting purposes.
 */
public class TestInfo {

    private final List<Map<String, Object>> testResults = new ArrayList<>();
    private long suiteStartTime;
    private long suiteEndTime;
    private String suiteName;

    public void setSuiteInfo(String suiteName) {
        this.suiteName = suiteName;
        this.suiteStartTime = System.currentTimeMillis();
    }

    public void endSuite() {
        this.suiteEndTime = System.currentTimeMillis();
    }

    public void addTestResult(ITestResult result) {
        Map<String, Object> info = new HashMap<>();
        info.put("methodName", result.getMethod().getMethodName());
        info.put("className", result.getTestClass().getName());
        info.put("description", result.getMethod().getDescription());
        info.put("status", getStatusString(result.getStatus()));
        info.put("duration", result.getEndMillis() - result.getStartMillis());
        info.put("groups", Arrays.asList(result.getMethod().getGroups()));

        if (result.getThrowable() != null) {
            info.put("error", result.getThrowable().getMessage());
        }
        testResults.add(info);
    }

    private String getStatusString(int status) {
        switch (status) {
            case ITestResult.SUCCESS: return "PASSED";
            case ITestResult.FAILURE: return "FAILED";
            case ITestResult.SKIP: return "SKIPPED";
            default: return "UNKNOWN";
        }
    }

    public String getSuiteDuration() {
        long duration = suiteEndTime - suiteStartTime;
        return TimeUnit.MILLISECONDS.toMinutes(duration) + "m "
                + (TimeUnit.MILLISECONDS.toSeconds(duration) % 60) + "s";
    }

    public int getTotalTests() { return testResults.size(); }

    public long getPassedCount() {
        return testResults.stream().filter(r -> "PASSED".equals(r.get("status"))).count();
    }

    public long getFailedCount() {
        return testResults.stream().filter(r -> "FAILED".equals(r.get("status"))).count();
    }

    public long getSkippedCount() {
        return testResults.stream().filter(r -> "SKIPPED".equals(r.get("status"))).count();
    }

    public String getSuiteName() { return suiteName; }

    public List<Map<String, Object>> getFailedTests() {
        List<Map<String, Object>> failed = new ArrayList<>();
        for (Map<String, Object> r : testResults) {
            if ("FAILED".equals(r.get("status"))) {
                failed.add(r);
            }
        }
        return failed;
    }

    public String getSummary() {
        return String.format("Suite: %s | Duration: %s | Total: %d | Passed: %d | Failed: %d | Skipped: %d",
                suiteName, getSuiteDuration(), getTotalTests(),
                getPassedCount(), getFailedCount(), getSkippedCount());
    }

    public void printSummary(ITestContext context) {
        System.out.println("\n========== TEST EXECUTION SUMMARY ==========");
        System.out.println("Suite: " + context.getSuite().getName());
        System.out.println("Test: " + context.getName());
        System.out.println("Passed: " + context.getPassedTests().size());
        System.out.println("Failed: " + context.getFailedTests().size());
        System.out.println("Skipped: " + context.getSkippedTests().size());
        System.out.println("=============================================\n");
    }
}
