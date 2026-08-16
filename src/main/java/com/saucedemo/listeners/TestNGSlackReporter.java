package com.saucedemo.listeners;

import com.slack.api.model.block.LayoutBlock;
import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.saucedemo.lib.base.SlackReporter.buildTestNgSlackMessage;
import static com.saucedemo.lib.base.SlackReporter.getProperty;
import static com.saucedemo.lib.base.SlackReporter.hasSuiteFailed;
import static com.saucedemo.lib.base.SlackReporter.sendNotification;

public class TestNGSlackReporter implements IReporter {

    private final Map<String, ArrayList<Object[]>> testSuite = new HashMap<>();
    private final Map<String, ArrayList<Object[]>> testClass = new HashMap<>();
    private String suiteDuration;
    private long totalTime = 0;

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        suites.stream().filter(suite -> !suite.getResults().isEmpty()).forEachOrdered(suite -> {
            String suiteName = suite.getName();
            ArrayList<Object[]> testNames = buildTestContextInfo(suite);
            suiteDuration = TimeUnit.MILLISECONDS.toMinutes(totalTime) + ":"
                    + (TimeUnit.MILLISECONDS.toSeconds(totalTime) % 60);
            testSuite.put(suiteName, testNames);
        });

        List<LayoutBlock> slackPayload = buildTestNgSlackMessage(suiteDuration, testSuite, testClass);

        try {
            boolean notifyOnlyOnFailure = Objects.nonNull(getProperty("NOTIFY_ONLY_ON_FAILURE"))
                    && getProperty("NOTIFY_ONLY_ON_FAILURE").equalsIgnoreCase("true");
            if (hasSuiteFailed() && notifyOnlyOnFailure) {
                sendNotification(slackPayload);
            } else if (!notifyOnlyOnFailure) {
                sendNotification(slackPayload);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ArrayList<Object[]> buildTestContextInfo(ISuite suite) {
        ArrayList<Object[]> testNames = new ArrayList<>();
        for (ISuiteResult suiteResult : suite.getResults().values()) {
            ITestContext ctx = suiteResult.getTestContext();
            String testContextName = ctx.getName();
            long duration = ctx.getEndDate().getTime() - ctx.getStartDate().getTime();
            String formatted = TimeUnit.MILLISECONDS.toMinutes(duration) + ":"
                    + (TimeUnit.MILLISECONDS.toSeconds(duration) % 60);
            boolean failed = ctx.getFailedTests().size() > 0;
            totalTime += duration;
            testNames.add(new Object[]{testContextName, formatted, failed});
            buildTestClassInfo(ctx);
        }
        return testNames;
    }

    private void buildTestClassInfo(ITestContext ctx) {
        ctx.getPassedTests().getAllResults().forEach(this::buildTestMethodInfo);
        ctx.getFailedTests().getAllResults().forEach(this::buildTestMethodInfo);
        ctx.getSkippedTests().getAllResults().stream()
                .filter(ITestResult::wasRetried)
                .forEachOrdered(result -> {
                    String methodName = Objects.nonNull(result.getTestName())
                            ? result.getTestName() : result.getName();
                    testClass.get(getTestClassName(result)).stream()
                            .filter(test -> test[0].equals(methodName))
                            .forEach(test -> test[2] = result.wasRetried());
                });
    }

    private void buildTestMethodInfo(ITestResult result) {
        String className = getTestClassName(result);
        String methodName = Objects.nonNull(result.getTestName())
                ? result.getTestName() : result.getName();
        int status = result.getStatus();
        boolean wasRetried = result.wasRetried();
        if (testClass.containsKey(className)) {
            testClass.get(className).add(new Object[]{methodName, status, wasRetried});
        } else {
            ArrayList<Object[]> methodInfo = new ArrayList<>();
            methodInfo.add(new Object[]{methodName, status, wasRetried});
            testClass.put(className, methodInfo);
        }
    }

    private String getTestClassName(ITestResult result) {
        String[] parts = result.getInstanceName().split("\\.");
        return parts[parts.length - 1] + "-->" + result.getTestContext().getName();
    }
}
