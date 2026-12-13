
package com.example.minishop.controller;

import com.example.minishop.domain.Product;
import com.example.minishop.dto.ProductCreateRequest;
import com.example.minishop.dto.ProductResponse;
import com.example.minishop.dto.ProductUpdateRequest;
import com.example.minishop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    // 생성자 주입(DI)
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 전체 상품 조회
    @GetMapping
    public List<Product> getProducts() {
        return productService.getProducts();
    }

    // [STEP 4-2 | 수정]
    // 상품 단건 조회 시 Redis 캐싱 기능 사용

    @GetMapping("/{id}")
    public ProductResponse getProductById(
            @PathVariable("id") Long id) {

        return productService.getProductResponseById(id);
    }

    // 상품 등록
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {

        Product product = productService.createProduct(request);

        URI location = URI.create(
                "/api/products/" + product.getId()
        );

        return ResponseEntity.created(location).body(product);
    }

    // 상품 수정
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductUpdateRequest request) {

        Product product = productService.updateProduct(id, request);

        return ResponseEntity.ok(product);
    }

    // 상품 삭제 (신규 추가)
    // DeleteMapping: DELETE 방식의 HTTP 요청 처리
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable("id") Long id) {

        // Service에 상품 삭제 요청
        productService.deleteProduct(id);

        // Void: 응답 본문에 반환할 데이터가 없음을 표현
        // noContent(): HTTP 204 No Content 상태 코드 지정
        // build(): 응답 본문 없이 HTTP 응답 객체 생성
        return ResponseEntity.noContent().build();
    }
}
