package mx.unam.aragon.repository;

import mx.unam.aragon.entity.PurchaseItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItemEntity, Long> {
}
