package com.example.minishop.service;

import com.example.minishop.domain.Product;
import com.example.minishop.dto.ProductCreateRequest;
import com.example.minishop.dto.ProductUpdateRequest;
import com.example.minishop.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

// [STEP 2-10-5 | 추가]
import org.springframework.dao.DataIntegrityViolationException;

// [STEP 2-10-7 | 추가]
import org.springframework.dao.OptimisticLockingFailureException;
import java.util.Objects;

import java.util.List;

// [STEP 4-2 | 추가]
// Redis에는 Entity가 아닌 응답 DTO를 저장하기 위해 사용
import com.example.minishop.dto.ProductResponse;

// Cacheable: 조회 결과를 캐시에 저장하고 재사용
// CacheEvict: 기존 캐시 데이터를 삭제
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // 생성자 주입
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 전체 상품 조회
    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    // 특정 상품 조회
    // [STEP 4-2 | 기존 유지]
    // 상품 수정 등에서 실제 DB 정보를 조회하기 위해 유지
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found. ID: " + id
                        )
                );
    }

    // ==========================================
    // [STEP 4-2 | 추가]
    // Redis를 이용한 상품 상세 조회
    // ==========================================

    // @Cacheable:
    // Redis에 데이터가 있으면 메서드를 실행하지 않고 반환
    // 데이터가 없으면 메서드를 실행하고 결과를 Redis에 저장

    // value: Redis에서 사용할 캐시 이름
    // key: 데이터를 구분하는 값
    // #p0: 첫 번째 매개변수인 상품 ID

    @Cacheable(value = "products", key = "#p0")
    @Transactional(readOnly = true)
    public ProductResponse getProductResponseById(Long id) {

        // 실제 DB에서 상품 조회
        Product product = getProductById(id);

        // Entity를 응답 DTO로 변환
        // 변환된 ProductResponse 객체가 Redis에 저장됨
        return ProductResponse.from(product);
    }

    // [STEP 2-10-5 | 추가]
    // 비관적 락을 사용하는 상품 조회
    private Product getProductByIdForUpdate(Long id) {

        return productRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found. ID: " + id
                        )
                );
    }

    // 신규 상품 등록

    // [STEP 4-2 | 추가]
    // 상품 등록 성공 후 기존 상품 캐시 삭제
    // allEntries = true: products 캐시의 모든 데이터 삭제
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(ProductCreateRequest request) {

        Product product = new Product(
                request.name(),
                request.price(),
                request.stockQuantity(),
                request.description()
        );

        return productRepository.save(product);
    }

    // [STEP 2-10-5 | 수정]
    // [STEP 2-10-7 | 수정]
    // 상품 수정: 비관적 락에서 낙관적 락 방식으로 변경

    // [STEP 4-2 | 추가]
    // 상품 수정 성공 후 이전 상품 캐시 삭제
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public Product updateProduct(
            Long id, ProductUpdateRequest request) {

        // [STEP 2-10-7 | 수정]
        // 잠금 조회 대신 일반 조회 사용

        // [STEP 4-2 | 기존 유지]
        // 캐시가 아닌 실제 DB에서 상품 조회
        Product product = getProductById(id);

        // [STEP 2-10-7 | 추가]
        // 사용자가 조회했던 버전과
        // 현재 데이터베이스의 상품 버전 비교
        // Objects.equals(): 두 객체의 값 비교
        if (!Objects.equals(
                product.getVersion(),
                request.version())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product has already been modified."
            );
        }

        // 상품 정보 변경
        product.update(
                request.name(),
                request.price(),
                request.stockQuantity(),
                request.description()
        );

        // [STEP 2-10-7 | 추가]
        try {

            // 변경 사항을 DB에 즉시 반영
            // Hibernate가 UPDATE 시 버전 검사 수행
            productRepository.flush();

        } catch (OptimisticLockingFailureException e) {

            // 조회 이후 다른 트랜잭션이
            // 상품을 먼저 변경한 경우 409 반환
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product has already been modified.",
                    e
            );
        }

        // 수정된 상품 정보 반환
        return product;
    }

    // [STEP 2-10-5 | 수정]
    // 기존 상품 삭제 (비관적 락 유지)

    // [STEP 4-2 | 추가]
    // 상품 삭제 성공 후 기존 상품 캐시 삭제
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public void deleteProduct(Long id) {

        // 상품 조회 및 잠금
        Product product = getProductByIdForUpdate(id);

        try {

            // 상품 삭제 대상으로 지정
            productRepository.delete(product);

            // [STEP 2-10-5 | 추가]
            // DELETE SQL 실행 및 제약조건 검사
            productRepository.flush();

        } catch (DataIntegrityViolationException e) {

            // 주문 내역 등에서 참조 중인 상품 삭제 방지
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product cannot be deleted.",
                    e
            );
        }
    }
}