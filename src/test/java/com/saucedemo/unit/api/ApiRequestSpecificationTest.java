package com.saucedemo.unit.api;

import com.saucedemo.api.core.ApiRequestSpecification;
import com.saucedemo.api.core.ContentType;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ApiRequestSpecificationTest {

    @Test
    public void buildsIndependentHeadersQueriesAndPayload() {
        Object payload = new Object();
        ApiRequestSpecification specification = new ApiRequestSpecification()
                .addBaseUrl("https://example.test/bookings")
                .setContentType(ContentType.APPLICATION_JSON)
                .addHeader("Accept", "application/json")
                .addQueryParam("active", true)
                .addPayload(payload)
                .build();

        Assert.assertEquals(specification.getBaseUrl(), "https://example.test/bookings");
        Assert.assertEquals(specification.getContentType(), "application/json");
        Assert.assertEquals(specification.getHeaders().get("Accept"), "application/json");
        Assert.assertEquals(specification.getQueryParams().get("active"), true);
        Assert.assertSame(specification.getContentObj(), payload);
    }
}
