package com.qshop.ecommerce.payment;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RazorpayCheckoutTest {

    private static final String KEY_ID = "rzp_test_northline";
    private static final String KEY_SECRET = "northline_test_secret";
    private static final AtomicInteger responseStatus = new AtomicInteger(200);
    private static final AtomicInteger calls = new AtomicInteger();
    private static final AtomicReference<String> authorization = new AtomicReference<>();
    private static final AtomicReference<String> requestBody = new AtomicReference<>();
    private static final HttpServer SERVER = start();

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void razorpay(DynamicPropertyRegistry registry) {
        registry.add("app.razorpay.key-id", () -> KEY_ID);
        registry.add("app.razorpay.key-secret", () -> KEY_SECRET);
        registry.add("app.razorpay.base-url", () -> "http://127.0.0.1:" + SERVER.getAddress().getPort());
    }

    @Test
    void checkoutRequiresASignedInCustomer() throws Exception {
        mvc.perform(post("/api/payments/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"redeemPoints":false,"items":[{"productId":1,"quantity":1}]}
                                """))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/payments/test-capture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":1,"outcome":"success"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void paysThroughRazorpayAndRejectsABadSignature() throws Exception {
        String token = token("anita@northline.shop", "Customer#12345");
        mvc.perform(post("/api/payments/test-capture")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":1,"outcome":"success"}
                                """))
                .andExpect(status().isNotFound());
        ProductSnapshot before = product("Cable Management Kit");
        int callsBefore = calls.get();

        MvcResult created = mvc.perform(post("/api/payments/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"redeemPoints":false,"items":[{"productId":%d,"quantity":1}]}
                                """.formatted(before.id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("razorpay"))
                .andExpect(jsonPath("$.keyId").value(KEY_ID))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.merchantName").value("Northline"))
                .andExpect(jsonPath("$.razorpayOrderId").value(startsWith("order_")))
                .andExpect(jsonPath("$.amount").value(49900))
                .andExpect(jsonPath("$.total").value(499.0))
                .andExpect(jsonPath("$.pointsRedeemed").value(0))
                .andReturn();

        String expectedAuth = "Basic " + Base64.getEncoder()
                .encodeToString((KEY_ID + ":" + KEY_SECRET).getBytes(StandardCharsets.UTF_8));
        org.junit.jupiter.api.Assertions.assertEquals(expectedAuth, authorization.get());
        org.junit.jupiter.api.Assertions.assertTrue(requestBody.get().contains("\"amount\":49900"));
        org.junit.jupiter.api.Assertions.assertTrue(requestBody.get().contains("\"currency\":\"INR\""));
        org.junit.jupiter.api.Assertions.assertTrue(requestBody.get().contains("\"receipt\":\"nl"));
        org.junit.jupiter.api.Assertions.assertEquals(callsBefore + 1, calls.get());
        org.junit.jupiter.api.Assertions.assertEquals(before.stock - 1, product("Cable Management Kit").stock);

        String body = created.getResponse().getContentAsString();
        long dbOrderId = longField(body, "dbOrderId");
        String razorpayOrderId = stringField(body, "razorpayOrderId");

        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"%s","razorpayPaymentId":"pay_bad","razorpaySignature":"00"}
                                """.formatted(dbOrderId, razorpayOrderId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment signature did not match"));
        org.junit.jupiter.api.Assertions.assertEquals(before.stock - 1, product("Cable Management Kit").stock);

        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"order_other","razorpayPaymentId":"pay_bad","razorpaySignature":"00"}
                                """.formatted(dbOrderId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order id does not match"));

        String staff = token("ravi@northline.shop", "Staff#12345");
        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + staff)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"%s","razorpayPaymentId":"pay_x","razorpaySignature":"00"}
                                """.formatted(dbOrderId, razorpayOrderId)))
                .andExpect(status().isNotFound());

        String paymentId = "pay_Northline1";
        String signature = Signatures.hmacSha256Hex(KEY_SECRET, razorpayOrderId + "|" + paymentId);
        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"%s","razorpayPaymentId":"%s","razorpaySignature":"%s"}
                                """.formatted(dbOrderId, razorpayOrderId, paymentId, signature)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.status").value("PAID"))
                .andExpect(jsonPath("$.order.paymentMode").value("RAZORPAY"))
                .andExpect(jsonPath("$.order.razorpayPaymentId").value(paymentId))
                .andExpect(jsonPath("$.order.code").value("NL-" + (1000 + dbOrderId)))
                .andExpect(jsonPath("$.alreadySettled").value(false))
                .andExpect(jsonPath("$.loyaltyPointsFromProducts").value(greaterThan(0)));

        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"%s","razorpayPaymentId":"%s","razorpaySignature":"%s"}
                                """.formatted(dbOrderId, razorpayOrderId, paymentId, signature)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadySettled").value(true));

        mvc.perform(post("/api/payments/cancel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d}
                                """.formatted(dbOrderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
        org.junit.jupiter.api.Assertions.assertEquals(before.stock - 1, product("Cable Management Kit").stock);
    }

    @Test
    void cancelRestoresStockAndRedeemedPoints() throws Exception {
        String token = token("anita@northline.shop", "Customer#12345");
        ProductSnapshot before = product("Cloth Mouse Pad");
        int pointsBefore = rewardPoints(token);

        MvcResult created = mvc.perform(post("/api/payments/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"redeemPoints":true,"items":[{"productId":%d,"quantity":1}]}
                                """.formatted(before.id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsRedeemed").value(greaterThan(0)))
                .andReturn();
        String createdBody = created.getResponse().getContentAsString();
        long dbOrderId = longField(createdBody, "dbOrderId");
        String razorpayOrderId = stringField(createdBody, "razorpayOrderId");
        int redeemed = (int) longField(createdBody, "pointsRedeemed");
        org.junit.jupiter.api.Assertions.assertEquals(before.stock - 1, product("Cloth Mouse Pad").stock);
        org.junit.jupiter.api.Assertions.assertEquals(pointsBefore - redeemed, rewardPoints(token));

        mvc.perform(post("/api/payments/cancel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d}
                                """.formatted(dbOrderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        org.junit.jupiter.api.Assertions.assertEquals(before.stock, product("Cloth Mouse Pad").stock);
        org.junit.jupiter.api.Assertions.assertEquals(pointsBefore, rewardPoints(token));

        mvc.perform(post("/api/payments/verify")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dbOrderId":%d,"razorpayOrderId":"%s","razorpayPaymentId":"pay_x","razorpaySignature":"00"}
                                """.formatted(dbOrderId, razorpayOrderId)))
                .andExpect(status().isConflict());
    }

    @Test
    void razorpayRejectionRollsBackTheOrder() throws Exception {
        String token = token("meera@northline.shop", "Admin#12345");
        ProductSnapshot before = product("USB Microphone");
        int callsBefore = calls.get();
        responseStatus.set(400);
        try {
            mvc.perform(post("/api/payments/orders")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"redeemPoints":false,"items":[{"productId":%d,"quantity":2}]}
                                    """.formatted(before.id)))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.message").value("Razorpay rejected the order"));
        } finally {
            responseStatus.set(200);
        }
        org.junit.jupiter.api.Assertions.assertEquals(callsBefore + 1, calls.get());
        org.junit.jupiter.api.Assertions.assertEquals(before.stock, product("USB Microphone").stock);
    }

    @Test
    void refusesAnOrderThatExceedsStock() throws Exception {
        String token = token("anita@northline.shop", "Customer#12345");
        ProductSnapshot monitor = product("27-inch Monitor");
        int callsBefore = calls.get();
        mvc.perform(post("/api/payments/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"redeemPoints":false,"items":[{"productId":%d,"quantity":%d}]}
                                """.formatted(monitor.id, monitor.stock + 1)))
                .andExpect(status().isConflict());
        org.junit.jupiter.api.Assertions.assertEquals(callsBefore, calls.get());
        org.junit.jupiter.api.Assertions.assertEquals(monitor.stock, product("27-inch Monitor").stock);
    }

    private int rewardPoints(String token) throws Exception {
        MvcResult result = mvc.perform(get("/api/account").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return (int) longField(result.getResponse().getContentAsString(), "rewardPoints");
    }

    private ProductSnapshot product(String name) throws Exception {
        MvcResult result = mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        int nameAt = body.indexOf("\"name\":\"" + name + "\"");
        org.junit.jupiter.api.Assertions.assertTrue(nameAt > 0, name);
        int objectStart = body.lastIndexOf('{', nameAt);
        int objectEnd = body.indexOf('}', nameAt);
        String object = body.substring(objectStart, objectEnd);
        return new ProductSnapshot(longField(object, "id"), (int) longField(object, "stockQuantity"));
    }

    private String token(String login, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"%s","password":"%s"}
                                """.formatted(login, password)))
                .andExpect(status().isOk())
                .andReturn();
        return stringField(result.getResponse().getContentAsString(), "token");
    }

    private static long longField(String json, String field) {
        String needle = "\"" + field + "\":";
        int start = json.indexOf(needle);
        org.junit.jupiter.api.Assertions.assertTrue(start >= 0, field);
        start += needle.length();
        int end = start;
        while (end < json.length() && "0123456789".indexOf(json.charAt(end)) >= 0) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }

    private static String stringField(String json, String field) {
        String needle = "\"" + field + "\":\"";
        int start = json.indexOf(needle);
        org.junit.jupiter.api.Assertions.assertTrue(start >= 0, field);
        start += needle.length();
        return json.substring(start, json.indexOf('"', start));
    }

    private static HttpServer start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/v1/orders", exchange -> {
                calls.incrementAndGet();
                authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
                requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                int code = responseStatus.get();
                byte[] response = code == 200
                        ? ("{\"id\":\"order_Test" + calls.get() + "\",\"entity\":\"order\",\"amount\":1,\"currency\":\"INR\"}")
                        .getBytes(StandardCharsets.UTF_8)
                        : "{\"error\":{\"description\":\"rejected\"}}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(code, response.length);
                exchange.getResponseBody().write(response);
                exchange.close();
            });
            server.start();
            return server;
        } catch (Exception ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private record ProductSnapshot(long id, int stock) {
    }
}
