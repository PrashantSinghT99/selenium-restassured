package com.saucedemo.lib.base;

import com.slack.api.Slack;
import com.slack.api.model.block.*;
import com.slack.api.model.block.composition.MarkdownTextObject;
import com.slack.api.model.block.composition.PlainTextObject;
import com.slack.api.model.block.element.BlockElements;
import com.slack.api.webhook.Payload;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class SlackReporter {

    public static Properties properties;
    public static List<LayoutBlock> blocksList = new ArrayList<>();

    static {
        try {
            properties = new Properties();
            properties.load(new FileInputStream(
                    System.getProperty("user.dir") + "/src/main/resources/slack.properties"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final String URL = properties.getProperty("WEBHOOK_URL");
    private static int TOTAL_PASSED_TESTS = 0;
    private static int TOTAL_FAILED_TESTS = 0;
    public static boolean IS_SUIT_FAILED;
    private static final String RESULT_UID = "ID-" + UUID.randomUUID().toString().substring(0, 10);
    private static final boolean SHOW_ONLY_FAILED = Objects.nonNull(properties.getProperty("SHOW_FAILED_RESULTS_ONLY"))
            && properties.getProperty("SHOW_FAILED_RESULTS_ONLY").equalsIgnoreCase("true");

    private SlackReporter() { }

    public static void sendNotification(List<LayoutBlock> blocksList) {
        Slack slack = Slack.getInstance();
        splitBlocksIntoChunks(blocksList).forEach(block -> {
            Payload payload = Payload.builder().blocks(block).build();
            try {
                System.out.println(slack.send(URL, payload) + "  " + RESULT_UID);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private static LayoutBlock buildBlockHeader(String headerText) {
        return Blocks.header(b -> HeaderBlock.builder()
                .text(PlainTextObject.builder().emoji(true).text(headerText).build()));
    }

    private static LayoutBlock buildDivider() {
        return Blocks.divider();
    }

    private static LayoutBlock buildMarkDownSection(String markDownText) {
        return Blocks.section(b -> SectionBlock.builder()
                .text(MarkdownTextObject.builder().text(markDownText).build()));
    }

    private static LayoutBlock buildContext(List<ContextBlockElement> elements) {
        return Blocks.context(b -> ContextBlock.builder().elements(elements));
    }

    private static List<ContextBlockElement> buildContextElements(String markDownText) {
        return BlockElements.asContextElements(
                MarkdownTextObject.builder().text(markDownText).build());
    }

    public static List<LayoutBlock> buildTestNgSlackMessage(
            String suiteDuration,
            Map<String, ArrayList<Object[]>> suiteInfo,
            Map<String, ArrayList<Object[]>> testInfo) {

        blocksList.add(buildContext(buildContextElements(
                "*Executed Suite on* " + BaseConfig.getEnvironment()
                        + " *| Base URL:* " + BaseConfig.getBaseUrl())));

        for (Map.Entry<String, ArrayList<Object[]>> entry : suiteInfo.entrySet()) {
            String suiteName = entry.getKey();
            ArrayList<Object[]> testContextInfo = entry.getValue();
            IS_SUIT_FAILED = isSuiteFailed(testContextInfo);

            blocksList.add(buildContext(buildContextElements("*Suite Info:*")));
            buildHeaderWithStatus(IS_SUIT_FAILED, suiteName);
            buildDurationInfo(suiteDuration);
            blocksList.add(buildDivider());

            testContextInfo.forEach(testContext -> {
                blocksList.add(buildContext(buildContextElements("*Test Class:*")));
                for (Map.Entry<String, ArrayList<Object[]>> e : testInfo.entrySet()) {
                    String[] classDetails = e.getKey().split("-->");
                    ArrayList<Object[]> testResults = e.getValue();
                    if (classDetails[1].equals(testContext[0])) {
                        Object[] resultCount = buildClassHeaderWithStats(classDetails[0], testResults);
                        if (!(SHOW_ONLY_FAILED && (int) resultCount[1] == 0)) {
                            blocksList.add(buildContext(buildContextElements("*Test Results:*")));
                            blocksList.add(buildDivider());
                        }
                        testResults.forEach(result -> {
                            String retried = result[2].equals(true) ? " [Retried]" : "";
                            if (result[1].equals(1)) {
                                if (!SHOW_ONLY_FAILED) {
                                    blocksList.add(buildContext(buildContextElements(
                                            "* PASS   " + result[0] + "*" + retried)));
                                }
                            } else {
                                blocksList.add(buildContext(buildContextElements(
                                        "* FAIL   " + result[0] + "*" + retried)));
                            }
                        });
                        TOTAL_PASSED_TESTS += (int) resultCount[0];
                        TOTAL_FAILED_TESTS += (int) resultCount[1];
                        blocksList.add(buildDivider());
                    }
                }
                blocksList.add(buildContext(buildContextElements(
                        "End of results for *" + testContext[0] + "*     Result ID: " + RESULT_UID)));
                blocksList.add(buildDivider());
            });

            blocksList.add(buildMarkDownSection(
                    "*Total Tests:* " + (TOTAL_PASSED_TESTS + TOTAL_FAILED_TESTS)
                            + "      *Passed:* " + TOTAL_PASSED_TESTS
                            + "      *Failed:* " + TOTAL_FAILED_TESTS));
            blocksList.add(buildContext(buildContextElements(
                    "End of results for suite *" + suiteName + "*")));
            blocksList.add(buildDivider());
            TOTAL_PASSED_TESTS = 0;
            TOTAL_FAILED_TESTS = 0;
        }
        return blocksList;
    }

    public static boolean isSuiteFailed(ArrayList<Object[]> allTests) {
        return allTests.stream().anyMatch(test -> test[2].equals(true));
    }

    private static void buildHeaderWithStatus(boolean failed, String name) {
        blocksList.add(buildBlockHeader((!failed ? "PASS   " : "FAIL   ") + name));
    }

    private static void buildDurationInfo(String duration) {
        String[] time = duration.split(":");
        String branchName = Objects.nonNull(System.getProperty("BRANCH_NAME"))
                ? "  | Branch: " + System.getProperty("BRANCH_NAME") : "";
        blocksList.add(buildContext(buildContextElements(
                "  Duration:  " + time[0] + " min " + time[1] + " sec" + branchName)));
    }

    private static Object[] buildClassHeaderWithStats(String className, ArrayList<Object[]> results) {
        int passed = (int) results.stream().filter(r -> r[1].equals(1)).count();
        int failed = (int) results.stream().filter(r -> r[1].equals(2)).count();
        String info = "        Passed: *" + passed + "*     Failed: *" + failed + "*";
        String header = (failed > 0 ? "*FAIL   " : "*PASS   ") + className + "*";
        blocksList.add(buildMarkDownSection(header + info));
        return new Object[]{passed, failed};
    }

    private static List<List<LayoutBlock>> splitBlocksIntoChunks(List<LayoutBlock> blocks) {
        List<List<LayoutBlock>> chunks = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i += 50) {
            chunks.add(blocks.subList(i, Math.min(i + 50, blocks.size())));
        }
        return chunks;
    }
}
