package com.goldenlife.backend.modules.user.mapper;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationResponse;
import com.goldenlife.backend.modules.user.dto.response.AdminUserSummaryResponse;
import com.goldenlife.backend.modules.user.dto.response.PagedResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(CustomerRegistrationRequest request, String encodedPassword) {
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email() != null && !request.email().isBlank() ? request.email().trim().toLowerCase() : null);
        user.setMobileNumber(request.mobileNumber().trim());
        user.setPasswordHash(encodedPassword);
        user.setAccountStatus(UserStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setMobileVerified(false);
        return user;
    }

    public CustomerRegistrationResponse toRegistrationResponse(User user) {
        return new CustomerRegistrationResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getAccountStatus(),
                user.getCreatedAt()
        );
    }

    public AdminUserSummaryResponse toAdminSummaryResponse(User user) {
        return new AdminUserSummaryResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                user.getCreatedAt()
        );
    }

    public UserStatusResponse toUserStatusResponse(User user) {
        return new UserStatusResponse(
                user.getUserId(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                user.getUpdatedAt()
        );
    }

    public <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
