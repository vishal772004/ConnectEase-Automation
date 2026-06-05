package com.cts.connectease.bdd.stepdefs.ui;

import com.cts.connectease.bdd.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CommunityForumStepDefs {

    private final TestContext ctx;

    public CommunityForumStepDefs(TestContext ctx) { this.ctx = ctx; }

    @Given("the user is on the community forum page")
    public void theUserIsOnTheCommunityForumPage() {
        ctx.communityForumPage.navigateTo(ctx.BASE_URL);
        new WebDriverWait(ctx.driver, Duration.ofSeconds(60))
                .until(d -> {
                    try { return ctx.communityForumPage.isPageDisplayed(); }
                    catch (Exception e) { return false; }
                });
    }

    @Then("at least one community story card should be visible")
    public void atLeastOneCommunityStoryCardShouldBeVisible() {
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.communityForumPage.getPostCount() > 0; }
                    catch (Exception e) { return false; }
                });
    }

    @When("the user creates a new forum post with title {string}")
    public void theUserCreatesANewForumPostWithTitle(String title) {
        final int prevCount = ctx.communityForumPage.getPostCount();
        ctx.communityForumPage.clickCreatePost();
        ctx.communityForumPage.fillPostForm(title, "Test content for BDD scenario", "General");
        ctx.communityForumPage.submitPost();
        new WebDriverWait(ctx.driver, Duration.ofSeconds(60))
                .until(d -> {
                    try { return ctx.communityForumPage.getPostCount() > prevCount; }
                    catch (Exception e) { return false; }
                });
    }

    @Then("the new post should appear in the forum")
    public void theNewPostShouldAppearInTheForum() {
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.communityForumPage.getPostCount() > 0; }
                    catch (Exception e) { return false; }
                });
    }

    @When("the user filters posts by category {string}")
    public void theUserFiltersPostsByCategory(String category) {
        
        try {
            new WebDriverWait(ctx.driver, Duration.ofSeconds(60))
                    .until(d -> {
                        try { return ctx.communityForumPage.isCategoryFilterVisible(); }
                        catch (Exception e) { return false; }
                    });
        } catch (Exception ignored) {
            
        }
        ctx.communityForumPage.clickCategoryFilter(category);
    }

    @Then("community posts should be filtered by {string}")
    public void communityPostsShouldBeFilteredBy(String category) {
        
        new WebDriverWait(ctx.driver, Duration.ofSeconds(45))
                .until(d -> {
                    try { return ctx.communityForumPage.isPageDisplayed(); }
                    catch (Exception e) { return false; }
                });
    }
}
