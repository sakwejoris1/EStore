package com.estore;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.estore.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EStoreApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void homeAndCatalogPagesRender() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Classic Tailored Jacket")));

        mockMvc.perform(get("/products").param("q", "Wireless"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Wireless Studio Buds")));

        mockMvc.perform(get("/products/classic-tailored-jacket"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Classic Tailored Jacket")));

        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Send us a message")));
    }

    @Test
    void restApiReturnsSeededProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(12));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").exists());
    }

    @Test
    void cartCouponAndCheckoutFlowWorks() throws Exception {
        Long productId = productRepository.findBySlug("classic-tailored-jacket").orElseThrow().getId();
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("productId", String.valueOf(productId))
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        mockMvc.perform(post("/cart/coupon")
                        .session(session)
                        .param("code", "SAVE10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SAVE10")));

        mockMvc.perform(post("/checkout")
                        .session(session)
                        .param("billingFirstName", "Jane")
                        .param("billingLastName", "Doe")
                        .param("billingEmail", "jane@example.com")
                        .param("billingPhone", "555-1234")
                        .param("billingAddress", "123 Market St")
                        .param("billingCountry", "United States")
                        .param("billingCity", "Los Angeles")
                        .param("billingState", "CA")
                        .param("billingZipCode", "90012")
                        .param("paymentMethod", "CASH_ON_DELIVERY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/orders/EST-*"));
    }

    @Test
    void demoLoginSucceeds() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "demo@estore.com")
                        .param("password", "demo123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account"));
    }

    @Test
    void contactAndNewsletterSubmissionsWork() throws Exception {
        mockMvc.perform(post("/contact")
                        .param("name", "Bob")
                        .param("email", "bob@example.com")
                        .param("subject", "Order question")
                        .param("message", "Hello support!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contact"));

        mockMvc.perform(post("/newsletter")
                        .param("email", "news@example.com")
                        .param("redirect", "/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
