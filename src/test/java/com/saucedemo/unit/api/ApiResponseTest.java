package com.saucedemo.unit.api;

import com.saucedemo.api.contracts.AuthResponse;
import com.saucedemo.api.core.ApiClientException;
import com.saucedemo.api.core.ApiResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ApiResponseTest {

    @Test
    public void deserializesTypedBody() {
        ApiResponse response = new ApiResponse();
        response.setResponseBody("{\"token\":\"worker-token\"}");

        Assert.assertEquals(response.bodyAs(AuthResponse.class), new AuthResponse("worker-token"));
    }

    @Test(expectedExceptions = ApiClientException.class)
    public void rejectsInvalidContractBody() {
        ApiResponse response = new ApiResponse();
        response.setResponseBody("not-json");
        response.bodyAs(AuthResponse.class);
    }

    @Test(expectedExceptions = ApiClientException.class)
    public void rejectsEmptyContractBody() {
        new ApiResponse().bodyAs(AuthResponse.class);
    }
}
