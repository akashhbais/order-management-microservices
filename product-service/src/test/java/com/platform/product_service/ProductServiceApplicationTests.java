package com.platform.product_service;

import com.platform.product_service.dto.ProductRequest;
import com.platform.product_service.model.Product;
import com.platform.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class ProductServiceApplicationTests {

	@Container
	static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.mongodb.uri",
				() -> mongoDBContainer.getReplicaSetUrl("product-service"));
	}

	@BeforeEach
	void cleanUp() {
		productRepository.deleteAll();
	}

	@Test
	void shouldCreateProduct() throws Exception {
		// GIVEN
		String body = objectMapper.writeValueAsString(getProductRequest());

		// WHEN + THEN (response)
		mockMvc.perform(MockMvcRequestBuilders.post("/api/product")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());

		// THEN (database)
		List<Product> products = productRepository.findAll();
		Assertions.assertEquals(1, products.size());
		Assertions.assertEquals("Iphone 16", products.get(0).getName());
	}

	@Test
	void shouldGetAllProducts() throws Exception {
		// GIVEN
		productRepository.save(Product.builder()
				.name("Samsung S24")
				.description("new samsung phone")
				.price(BigDecimal.valueOf(1200))
				.build());

		// WHEN + THEN
		mockMvc.perform(MockMvcRequestBuilders.get("/api/product"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Samsung S24"))
				.andExpect(jsonPath("$[0].price").value(1200));
	}

	private ProductRequest getProductRequest() {
		return ProductRequest.builder()
				.name("Iphone 16")
				.description("almost latest")
				.price(BigDecimal.valueOf(1100))
				.build();
	}
}