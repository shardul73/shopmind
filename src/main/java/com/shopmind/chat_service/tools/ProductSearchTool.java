package com.shopmind.chat_service.tools;

import com.shopmind.chat_service.entity.Product;
import com.shopmind.chat_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductSearchTool {

    private final ProductRepository productRepository;

    @Tool(description = "Search products from the database by category and/or maximum price budget. " +
            "Category examples: 'laptop', 'mobile', 'tablet'. " +
            "Call this tool when user asks for product recommendations or mentions a budget. " +
            "Always call this tool for product queries — never answer from your own knowledge.")
    public String searchProducts(String category, Double maxPrice) {

        log.info("Tool invoked — category: {}, maxPrice: {}", category, maxPrice);

        List<Product> products = fetchProducts(category, maxPrice);

        log.info("Products found: {}", products.size());

        if (products.isEmpty()) {
            return "No products found in our catalog for the given criteria. " +
                    "Please try a different category or budget.";
        }

        return formatProducts(products);
    }

    private List<Product> fetchProducts(String category, Double maxPrice) {
        if (category != null && maxPrice != null) {
            return productRepository.findByCategoryAndMaxPrice(category, maxPrice);
        } else if (category != null) {
            return productRepository.findByCategory(category);
        } else if (maxPrice != null) {
            return productRepository.findByPriceLessThanEqual(maxPrice);
        }
        return productRepository.findAll();
    }

    private String formatProducts(List<Product> products) {
        return products.stream()
                .map(p -> String.format(
                        "ID: %d | Name: %s | Brand: %s | Price: ₹%.0f | %s | Availability: %s",
                        p.getId(),
                        p.getName(),
                        p.getBrand(),
                        p.getPrice(),
                        p.getDescription(),
                        p.isInStock() ? "In Stock" : "Out of Stock"
                ))
                .collect(Collectors.joining("\n"));
    }
}
