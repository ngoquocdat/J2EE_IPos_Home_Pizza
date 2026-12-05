package com.pizzahome.ipos;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface Categories extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);
}

interface Products extends JpaRepository<Product, Long> {

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCaseAndCategoryId(
            String name, Long categoryId, Pageable pageable);

    Page<Product> findByActiveTrueAndNameContainingIgnoreCase(
            String name, Pageable pageable);
}

interface Tables extends JpaRepository<DiningTable, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from DiningTable t where t.id = :id")
    Optional<DiningTable> lock(@Param("id") Long id);
}

interface Orders extends JpaRepository<SaleOrder, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from SaleOrder o where o.id = :id")
    Optional<SaleOrder> lock(@Param("id") Long id);

    List<SaleOrder> findByStageInOrderByCreatedAtAsc(Collection<Stage> stages);

    List<SaleOrder> findAllByOrderByCreatedAtDesc();
}

interface Items extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderIdOrderByIdAsc(Long orderId);
}

interface StaffAccounts extends JpaRepository<Staff, Long> {

    Optional<Staff> findByUsername(String username);
}
