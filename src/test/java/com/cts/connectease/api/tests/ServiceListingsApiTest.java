package com.cts.connectease.api.tests;

import com.cts.connectease.api.base.BaseApiTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

public class ServiceListingsApiTest extends BaseApiTest {

    @Test(priority = 1,
          description = "CE-LIST-TC001: GET /api/v1/listings/filter — default params returns 200 paginated list")
    public void filterDefault() {
        Response response = noAuth().when()
                .get("/api/v1/listings/filter?sortType=newest&page=0&size=10")
                .then().extract().response();

        System.out.println("[CE-LIST-TC001] Status : " + response.getStatusCode());
        System.out.println("[CE-LIST-TC001] Body   : " + response.getBody().asString());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for default listing filter");

        Assert.assertNotNull(response.jsonPath().get("content"),      "content array must be present");
        Assert.assertNotNull(response.jsonPath().get("totalElements"), "totalElements must be present");
        Assert.assertNotNull(response.jsonPath().get("totalPages"),    "totalPages must be present");

        List<Map<String, Object>> content = response.jsonPath().getList("content");
        if (content != null && !content.isEmpty() && testSid == null) {
            testSid = String.valueOf(content.get(0).get("sid"));
            System.out.println("   testSid saved from listings: " + testSid);
        }

        System.out.println("✔ CE-LIST-TC001 PASSED: Paginated listing returned successfully");
    }

    @Test(priority = 2,
          description = "CE-LIST-TC002: GET /api/v1/listings/filter — city=Chennai returns only Chennai services")
    public void filterByCity() {
        
        Response response = noAuth().when()
                .get("/api/v1/listings/filter?city=Chennai")
                .then().extract().response();

        System.out.println("[CE-LIST-TC002] Status : " + response.getStatusCode());
        System.out.println("[CE-LIST-TC002] Body   : " + response.getBody().asString());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for city filter");

        List<Map<String, Object>> content = response.jsonPath().getList("content");
        Assert.assertNotNull(content, "content array must be present");

        for (Map<String, Object> item : content) {
            String city = String.valueOf(item.get("city"));
            Assert.assertTrue(city.equalsIgnoreCase("Chennai"),
                    "All filtered results must have city=Chennai (case-insensitive), but found: " + city);
        }

        System.out.println("✔ CE-LIST-TC002 PASSED: City filter works — " + content.size()
                + " Chennai results");
    }

    @Test(priority = 3,
          description = "CE-LIST-TC003: GET /api/v1/listings/filter — sortType=price_asc returns ascending prices")
    public void filterSortPriceAsc() {
        Response response = noAuth().when()
                .get("/api/v1/listings/filter?sortType=price_asc")
                .then().extract().response();

        System.out.println("[CE-LIST-TC003] Status : " + response.getStatusCode());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for price_asc sort");

        List<Map<String, Object>> content = response.jsonPath().getList("content");
        Assert.assertNotNull(content, "content array must be present");

        if (content.size() > 1) {
            for (int i = 0; i < content.size() - 1; i++) {
                double price1 = ((Number) content.get(i).get("price")).doubleValue();
                double price2 = ((Number) content.get(i + 1).get("price")).doubleValue();
                Assert.assertTrue(price1 <= price2,
                        "Prices must be in ascending order: " + price1 + " > " + price2
                        + " at index " + i);
            }
        }

        System.out.println("✔ CE-LIST-TC003 PASSED: Results returned in ascending price order");
    }

    @Test(priority = 4,
          description = "CE-LIST-TC004: GET /api/v1/listings/filter — combined filters return correctly filtered results")
    public void filterCombined() {
        Response response = noAuth().when()
                .get("/api/v1/listings/filter?city=Chennai&maxPrice=5000&minRating=3&sortType=price_asc")
                .then().extract().response();

        System.out.println("[CE-LIST-TC004] Status : " + response.getStatusCode());
        System.out.println("[CE-LIST-TC004] Body   : " + response.getBody().asString());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for combined filters");

        List<Map<String, Object>> content = response.jsonPath().getList("content");
        Assert.assertNotNull(content, "content array must be present");

        for (Map<String, Object> item : content) {
            
            String city = String.valueOf(item.get("city"));
            Assert.assertTrue(city.equalsIgnoreCase("Chennai"),
                    "All results must be from Chennai (case-insensitive), but found: " + city);
            
            double price = ((Number) item.get("price")).doubleValue();
            Assert.assertTrue(price <= 5000,
                    "Price " + price + " exceeds maxPrice=5000");
            
            if (item.get("averageRating") != null) {
                double rating = ((Number) item.get("averageRating")).doubleValue();
                Assert.assertTrue(rating >= 3.0,
                        "averageRating " + rating + " is below minRating=3");
            }
        }

        System.out.println("✔ CE-LIST-TC004 PASSED: Combined filters applied correctly");
    }

    @Test(priority = 5,
          description = "CE-LIST-TC005: GET /api/services — paginated all services returns 200")
    public void getAllServicesPaginated() {
        Response response = noAuth().when()
                .get("/api/services?page=0&size=10")
                .then().extract().response();

        System.out.println("[CE-LIST-TC005] Status : " + response.getStatusCode());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for GET /api/services");

        Assert.assertNotNull(response.jsonPath().get("content"),      "content array must be present");
        Assert.assertNotNull(response.jsonPath().get("totalElements"), "totalElements must be present");
        Assert.assertNotNull(response.jsonPath().get("totalPages"),    "totalPages must be present");

        System.out.println("✔ CE-LIST-TC005 PASSED: Paginated services list returned");
    }

    @Test(priority = 6,
          description = "CE-LIST-TC006: GET /api/services/vendor/{vendorId} — vendor's public listings")
    public void getVendorPublicListings() {
        Assert.assertNotNull(vendorUid, "Precondition: vendorUid must be set by AuthApiTest");

        Response response = noAuth().when()
                .get("/api/services/vendor/" + vendorUid)
                .then().extract().response();

        System.out.println("[CE-LIST-TC006] Status : " + response.getStatusCode());
        System.out.println("[CE-LIST-TC006] Body   : " + response.getBody().asString());

        Assert.assertEquals(status(response), 200,
                "Expected 200 OK for vendor public listings");

        Assert.assertNotNull(response.jsonPath().get("$"),
                "Response body must be a non-null array");

        System.out.println("✔ CE-LIST-TC006 PASSED: Vendor public listings fetched");
    }
}
