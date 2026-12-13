
package com.example.minishop.repository;

import com.example.minishop.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// [STEP 2-10-3 | 추가]
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    // [STEP 2-10-3 | 추가]
    // 상품을 조회하면서 비관적 쓰기 잠금을 설정한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    // JPQL: Product Entity에서 ID가 일치하는 상품 조회
    @Query("SELECT p FROM Product p WHERE p.id = :id")

    // 전달받은 id를 JPQL의 :id에 연결한다.
    Optional<Product> findByIdForUpdate(
            @Param("id") Long id
    );
}
