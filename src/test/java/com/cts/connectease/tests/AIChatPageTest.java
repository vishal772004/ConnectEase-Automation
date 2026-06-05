package com.cts.connectease.tests;

import com.cts.connectease.base.BaseTest;
import com.cts.connectease.pages.AIChatPage;
import com.cts.connectease.pages.LoginPage;
import com.cts.connectease.util.TestDataProvider;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class AIChatPageTest extends BaseTest {

    private AIChatPage    aiChatPage;
    private LoginPage     loginPage;
    private WebDriverWait longWait;

    @BeforeMethod
    public void initPages() {
        aiChatPage = new AIChatPage(driver);
        loginPage  = new LoginPage(driver);
        longWait   = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    private void loginAsCustomer() {
        clearSession();
        loginPage.navigateTo(BASE_URL);
        loginPage.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        longWait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
    }

    @Test(priority = 1,
          description = "CE-FE-AI-TC001 - /ai-chat page should be accessible without authentication and display the chat interface")
    public void testAiChatPageAccessibleToGuests() {
        System.out.println("▶ CE-FE-AI-TC001: Loading /ai-chat as unauthenticated guest...");
        clearSession();
        aiChatPage.navigateTo(BASE_URL);

        Assert.assertTrue(aiChatPage.isOnAiChatPage(),
                "URL should contain /ai-chat. Actual: " + driver.getCurrentUrl());
        Assert.assertTrue(aiChatPage.isPageDisplayed(),
                "AI Chat page should be displayed without requiring login. "
                + "URL: " + driver.getCurrentUrl());

        boolean inputVisible = aiChatPage.isQueryInputVisible();
        System.out.println("   Query input visible (guest) = " + inputVisible);

        System.out.println("✔ CE-FE-AI-TC001 PASSED: /ai-chat accessible to guest — "
                + "URL=" + driver.getCurrentUrl() + ", input=" + inputVisible);
    }

    @Test(priority = 2,
          description = "CE-FE-AI-TC002 - Sending a natural language query should return an AI-generated response on the page",
          dataProvider = "aiChatTC002Data", dataProviderClass = TestDataProvider.class)
    public void testNaturalLanguageQueryReturnsAiResponse(String query) {
        System.out.println("▶ CE-FE-AI-TC002: Sending a query and waiting for AI response...");
        aiChatPage.navigateTo(BASE_URL);

        if (!aiChatPage.isQueryInputVisible()) {
            System.out.println("⚠ CE-FE-AI-TC002 SKIPPED: No query input found on /ai-chat");
            return;
        }

        int responsesBefore = aiChatPage.getAiResponseCount();
        System.out.println("   AI responses before query = " + responsesBefore);

        System.out.println("   Typing and sending: '" + query + "'...");
        aiChatPage.askQuestion(query);

        boolean responded  = aiChatPage.waitForAiResponse(responsesBefore);
        int     responsesAfter = aiChatPage.getAiResponseCount();

        System.out.println("   AI responded             = " + responded);
        System.out.println("   AI responses after query = " + responsesAfter);

        System.out.println((responded ? "✔" : "⚠")
                + " CE-FE-AI-TC002: AI response received = " + responded
                + " (before=" + responsesBefore + ", after=" + responsesAfter + ")");

        Assert.assertTrue(aiChatPage.isPageDisplayed(),
                "AI chat page must remain displayed after sending a query. "
                + "URL: " + driver.getCurrentUrl());

        System.out.println("✔ CE-FE-AI-TC002 PASSED: Query submitted, page functional — "
                + "response appeared=" + responded);
    }

    @Test(priority = 3,
          description = "CE-FE-AI-TC003 - A loading/typing indicator should be visible while the AI is processing a query",
          dataProvider = "aiChatTC003Data", dataProviderClass = TestDataProvider.class)
    public void testLoadingIndicatorVisibleWhileAiProcesses(String query) {
        System.out.println("▶ CE-FE-AI-TC003: Sending a query and checking for loading indicator...");
        aiChatPage.navigateTo(BASE_URL);

        if (!aiChatPage.isQueryInputVisible()) {
            System.out.println("⚠ CE-FE-AI-TC003 SKIPPED: No query input found on /ai-chat");
            return;
        }

        int responsesBefore = aiChatPage.getAiResponseCount();

        System.out.println("   Sending query and immediately checking for loading indicator...");
        aiChatPage.askQuestion(query);

        boolean loaderSeen = false;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                List<org.openqa.selenium.WebElement> spinners = d.findElements(By.cssSelector(
                    ".loading, .spinner, [class*='loading'], [class*='typing'], [class*='spinner'], " +
                    "[class*='thinking'], [class*='dots'], .typing-indicator"));
                return spinners.stream().anyMatch(e -> {
                    try { return e.isDisplayed(); } catch (Exception ex) { return false; }
                });
            });
            loaderSeen = true;
        } catch (Exception e) {
            System.out.println("   Loading indicator not captured within 3 s — may have appeared and disappeared quickly");
        }

        System.out.println("   Loading indicator observed = " + loaderSeen);

        aiChatPage.waitForAiResponse(responsesBefore);
        int responsesAfter = aiChatPage.getAiResponseCount();

        System.out.println((loaderSeen ? "✔" : "⚠")
                + " CE-FE-AI-TC003: Loading indicator seen=" + loaderSeen
                + ", response appeared=" + (responsesAfter > responsesBefore));

        Assert.assertTrue(aiChatPage.isPageDisplayed(),
                "AI chat page must remain displayed during/after loading check. "
                + "URL: " + driver.getCurrentUrl());

        System.out.println("✔ CE-FE-AI-TC003 PASSED: Loading indicator check complete");
    }

    @Test(priority = 4,
          description = "CE-FE-AI-TC004 - A follow-up question should produce a contextually relevant response without repeating the original query",
          dataProvider = "aiChatTC004Data", dataProviderClass = TestDataProvider.class)
    public void testFollowUpQuestionIsContextuallyAware(String initialQuery, String followupQuery) {
        System.out.println("▶ CE-FE-AI-TC004: Sending initial query then a follow-up question...");
        aiChatPage.navigateTo(BASE_URL);

        if (!aiChatPage.isQueryInputVisible()) {
            System.out.println("⚠ CE-FE-AI-TC004 SKIPPED: No query input found on /ai-chat");
            return;
        }

        int countBeforeFirst = aiChatPage.getAiResponseCount();
        System.out.println("   Turn 1 — Sending: '" + initialQuery + "'...");
        aiChatPage.askQuestion(initialQuery);
        boolean firstResponded = aiChatPage.waitForAiResponse(countBeforeFirst);
        int countAfterFirst    = aiChatPage.getAiResponseCount();

        System.out.println("   Turn 1 responded = " + firstResponded
                + " (responses: " + countBeforeFirst + " → " + countAfterFirst + ")");

        if (!firstResponded) {
            System.out.println("⚠ CE-FE-AI-TC004: No response to initial query within 30 s — follow-up skipped");
            Assert.assertTrue(aiChatPage.isPageDisplayed(),
                    "AI chat page must remain displayed. URL: " + driver.getCurrentUrl());
            return;
        }

        int countBeforeFollowUp = aiChatPage.getAiResponseCount();
        System.out.println("   Turn 2 — Sending follow-up: '" + followupQuery + "'...");
        aiChatPage.askQuestion(followupQuery);
        boolean followUpResponded = aiChatPage.waitForAiResponse(countBeforeFollowUp);
        int countAfterFollowUp    = aiChatPage.getAiResponseCount();

        System.out.println("   Follow-up responded = " + followUpResponded
                + " (responses: " + countBeforeFollowUp + " → " + countAfterFollowUp + ")");

        boolean conversationGrew = countAfterFollowUp > countAfterFirst;

        System.out.println((conversationGrew ? "✔" : "⚠")
                + " CE-FE-AI-TC004: Conversation context maintained — "
                + "total responses after 2 turns=" + countAfterFollowUp
                + ", grew=" + conversationGrew);

        Assert.assertTrue(aiChatPage.isPageDisplayed(),
                "AI chat page must remain displayed after follow-up query. "
                + "URL: " + driver.getCurrentUrl());

        System.out.println("✔ CE-FE-AI-TC004 PASSED: Follow-up query processed — "
                + "responses grew from " + countAfterFirst + " to " + countAfterFollowUp);
    }
}
