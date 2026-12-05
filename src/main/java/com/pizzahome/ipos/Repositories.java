package com.pizzahome.ipos;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
interface Categories extends JpaRepository<Category,Long>{ Optional<Category> findByName(String name); }
interface Products extends JpaRepository<Product,Long>{
 Page<Product> findByNameContainingIgnoreCase(String name,Pageable p);
 Page<Product> findByNameContainingIgnoreCaseAndCategoryId(String name,Long categoryId,Pageable p);
 Page<Product> findByActiveTrueAndNameContainingIgnoreCase(String name,Pageable p);
}
interface Tables extends JpaRepository<DiningTable,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select t from DiningTable t where t.id=:id") Optional<DiningTable> lock(@Param("id") Long id);
}
interface Orders extends JpaRepository<SaleOrder,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select o from SaleOrder o where o.id=:id") Optional<SaleOrder> lock(@Param("id") Long id);
 List<SaleOrder> findByStageInOrderByCreatedAtAsc(Collection<Stage> stages);
 List<SaleOrder> findAllByOrderByCreatedAtDesc();
}
interface Items extends JpaRepository<OrderItem,Long>{ List<OrderItem> findByOrderIdOrderByIdAsc(Long orderId); }
interface StaffAccounts extends JpaRepository<Staff,Long>{ Optional<Staff> findByUsername(String username); }
