package com.goldenlife.backend.modules.support;

import com.goldenlife.backend.modules.support.dto.request.CreateTicketRequest;
import com.goldenlife.backend.modules.support.dto.request.CreateMessageRequest;
import com.goldenlife.backend.modules.support.entity.SupportCategory;
import com.goldenlife.backend.modules.support.entity.SupportTicket;
import com.goldenlife.backend.modules.support.enums.*;
import com.goldenlife.backend.modules.support.exception.SupportException;
import com.goldenlife.backend.modules.support.repository.*;
import com.goldenlife.backend.modules.support.service.impl.SupportServiceImpl;
import com.goldenlife.backend.modules.membership.repository.CustomerMembershipRepository;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportUnitTests {
    @Mock
    SupportTicketRepository ticketRepository;
    @Mock
    SupportCategoryRepository categoryRepository;
    @Mock
    SupportMessageRepository messageRepository;
    @Mock
    SupportAssignmentRepository assignmentRepository;
    @Mock
    SupportStatusHistoryRepository statusHistoryRepository;
    @Mock
    SupportEscalationRepository escalationRepository;
    @Mock
    SupportAttachmentRepository attachmentRepository;
    @Mock
    SupportInternalNoteRepository internalNoteRepository;
    @Mock
    SupportSatisfactionSurveyRepository surveyRepository;
    @Mock
    SupportSlaPolicyRepository slaRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    OrderEntityRepository orderRepository;
    @Mock
    CustomerMembershipRepository membershipRepository;

    private SupportServiceImpl service;
    private User customer;

    @BeforeEach
    void setUp() {
        customer = new User();
        ReflectionTestUtils.setField(customer, "userId", 10L);
        ReflectionTestUtils.setField(customer, "fullName", "Test Customer");
        service = new SupportServiceImpl(ticketRepository, categoryRepository, messageRepository, assignmentRepository,
                statusHistoryRepository,
                escalationRepository, attachmentRepository, internalNoteRepository, surveyRepository, slaRepository,
                userRepository, orderRepository, membershipRepository);
    }

    @Test
    @DisplayName("Ticket creation requires active category and associates authenticated customer")
    void createTicket() {
        SupportCategory category = new SupportCategory();
        category.setSupportCategoryId(3L);
        category.setCategoryName("Orders");
        category.setCategoryCode("ORDERS");
        category.setDefaultPriority(TicketPriority.HIGH);
        category.setActive(true);
        when(userRepository.findById(10L)).thenReturn(Optional.of(customer));
        when(categoryRepository.findBySupportCategoryIdAndActiveTrue(3L)).thenReturn(Optional.of(category));
        when(ticketRepository.save(any(SupportTicket.class))).thenAnswer(i -> i.getArgument(0));

        var response = service.createTicket(10L, new CreateTicketRequest(3L, "Damaged item",
                "The package arrived damaged", null, null, null, TicketSource.WEBSITE, null, null));

        assertEquals(10L, response.customerId());
        assertEquals(TicketStatus.OPEN, response.status());
        assertEquals(TicketPriority.HIGH, response.priority());
        assertTrue(response.ticketNumber().startsWith("GLT-"));
    }

    @Test
    @DisplayName("Customer cannot access another customer's ticket")
    void ownership() {
        SupportTicket ticket = new SupportTicket();
        ReflectionTestUtils.setField(ticket, "supportTicketId", 99L);
        ticket.setUser(customer);
        when(ticketRepository.findBySupportTicketId(99L)).thenReturn(Optional.of(ticket));
        assertThrows(SupportException.class, () -> service.getCustomerTicket(11L, 99L));
    }

    @Test
    @DisplayName("Closed ticket rejects customer messages")
    void closedMessage() {
        SupportTicket ticket = new SupportTicket();
        ReflectionTestUtils.setField(ticket, "supportTicketId", 99L);
        ticket.setUser(customer);
        ticket.setStatus(TicketStatus.CLOSED);
        when(ticketRepository.findBySupportTicketId(99L)).thenReturn(Optional.of(ticket));
        assertThrows(SupportException.class,
                () -> service.addCustomerMessage(10L, 99L, new CreateMessageRequest("Too late")));
    }
}
