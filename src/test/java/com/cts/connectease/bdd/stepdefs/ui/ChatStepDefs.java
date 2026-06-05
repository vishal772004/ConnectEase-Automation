package com.cts.connectease.bdd.stepdefs.ui;

import com.cts.connectease.bdd.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

public class ChatStepDefs {

    private final TestContext ctx;

    public ChatStepDefs(TestContext ctx) { this.ctx = ctx; }

    @Given("the user is on the chat page")
    public void theUserIsOnTheChatPage() {
        ctx.chatPage.navigateTo(ctx.BASE_URL);
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.chatPage.isPageDisplayed(); }
                    catch (Exception e) { return false; }
                });

        if (ctx.chatPage.hasChatSessions()) {
            ctx.chatPage.openFirstSession();
            new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                    .until(d -> {
                        try { return ctx.chatPage.isMessageInputVisible(); }
                        catch (Exception e) { return false; }
                    });
        }
    }

    @Then("the chat interface should be visible")
    public void theChatInterfaceShouldBeVisible() {
        
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.chatPage.isPageDisplayed(); }
                    catch (Exception e) { return false; }
                });
    }

    @When("the user clicks Chat with Vendor")
    public void theUserClicksChatWithVendor() {
        
        Assert.assertTrue(ctx.serviceDetailPage.isChatWithVendorButtonVisible(),
                "Chat with Vendor button not found on this service detail page");
        ctx.serviceDetailPage.clickChatWithVendor();
    }

    @Then("the chat panel should be open")
    public void theChatPanelShouldBeOpen() {
        
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.chatPage.isMessageInputVisible(); }
                    catch (Exception e) { return false; }
                });
    }

    @When("the user sends a message {string}")
    public void theUserSendsAMessage(String message) {
        Assert.assertTrue(ctx.chatPage.isMessageInputVisible(),
                "Cannot send a message — chat panel is not open. " +
                "Ensure a session is open (TC002: click Chat with Vendor first).");

        final int prevCount = ctx.chatPage.getMessageCount();
        ctx.chatPage.sendMessage(message);
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.chatPage.getMessageCount() > prevCount; }
                    catch (Exception e) { return false; }
                });
    }

    @Then("the message should appear in the chat window")
    public void theMessageShouldAppearInTheChatWindow() {
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.chatPage.getMessageCount() > 0; }
                    catch (Exception e) { return false; }
                });
    }
}
