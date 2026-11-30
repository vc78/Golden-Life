package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderNote;
import com.goldenlife.backend.modules.order.enums.OrderNoteVisibility;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderNoteRepository extends JpaRepository<OrderNote, Long> {

    @EntityGraph(attributePaths = {"createdBy"})
    List<OrderNote> findByOrder_OrderIdOrderByNoteIdDesc(Long orderId);

    @EntityGraph(attributePaths = {"createdBy"})
    List<OrderNote> findByOrder_OrderIdAndVisibilityOrderByNoteIdDesc(Long orderId, OrderNoteVisibility visibility);
}
