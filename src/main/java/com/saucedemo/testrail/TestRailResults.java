package com.saucedemo.testrail;

import org.testng.ITestNGMethod;
import org.testng.ITestResult;

import java.lang.reflect.Method;

public class TestRailResults {

    private static final int TEST_RAIL_RUN_ID = Integer.parseInt(
            System.getenv("TESTRAIL_RUN_ID") != null ? System.getenv("TESTRAIL_RUN_ID") : "0");

    public int[] returnTestCaseId(ITestResult result) {
        ITestNGMethod testNGMethod = result.getMethod();
        Method method = testNGMethod.getConstructorOrMethod().getMethod();
        TestRail annotation = method.getAnnotation(TestRail.class);
        try {
            return annotation.testCaseId();
        } catch (Exception e) {
            return null;
        }
    }

    public void addResultPassed(ITestResult result) {
        System.out.println("===============================================");
        ITestNGMethod m = result.getMethod();
        String methodName = m.getMethodName();
        String description = result.getMethod().getDescription();
        int[] testCaseIds = returnTestCaseId(result);
        if (testCaseIds != null && TEST_RAIL_RUN_ID != 0) {
            String comment = "Automated TestNG Test - PASS;\n\nTest method name = " + methodName
                    + "\n\nTest method description = " + description;
            try {
                for (int caseId : testCaseIds) {
                    System.out.println("TestRail: Reporting PASS for case " + caseId);
                    TestRailAPI.addResult(1, comment, TEST_RAIL_RUN_ID, caseId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("TestRail: Results not recorded for " + methodName
                    + " (runId=" + TEST_RAIL_RUN_ID + ")");
        }
        System.out.println("===============================================");
    }

    public void addResultFailed(ITestResult result) {
        System.out.println("===============================================");
        String errorMessage = result.getThrowable().toString();
        ITestNGMethod m = result.getMethod();
        String methodName = m.getMethodName();
        String description = result.getMethod().getDescription();
        int[] testCaseIds = returnTestCaseId(result);
        if (testCaseIds != null && TEST_RAIL_RUN_ID != 0) {
            String comment = "Automated TestNG Test - FAIL\n\nTest method name = " + methodName
                    + "\n\nTest method description = " + description
                    + "\n\nFailure Message = " + errorMessage;
            try {
                for (int caseId : testCaseIds) {
                    System.out.println("TestRail: Reporting FAIL for case " + caseId);
                    TestRailAPI.addResult(4, comment, TEST_RAIL_RUN_ID, caseId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("TestRail: Results not recorded for " + methodName
                    + " (runId=" + TEST_RAIL_RUN_ID + ")");
        }
        System.out.println("===============================================");
    }
}
