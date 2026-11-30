package com.goldenlife.backend.modules.user.mapper;

import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerProfileMapper {

    public CustomerProfileResponse toResponse(User user, CustomerProfile profile) {
        return new CustomerProfileResponse(
                user.getUserId(),
                profile != null ? profile.getCustomerId() : null,
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                profile != null ? profile.getDateOfBirth() : null,
                profile != null ? profile.getGender() : null,
                profile != null ? profile.getProfileImageUrl() : null,
                profile != null ? profile.getAlternateMobileNumber() : null,
                profile != null ? profile.getPreferredLanguage() : null,
                profile != null ? profile.getOccupation() : null,
                user.getCreatedAt(),
                profile != null && profile.getUpdatedAt() != null ? profile.getUpdatedAt() : user.getUpdatedAt()
        );
    }

    public AdminUserDetailResponse toAdminDetailResponse(
            User user,
            CustomerProfile profile,
            List<String> roles,
            List<String> permissions
    ) {
        return new AdminUserDetailResponse(
                user.getUserId(),
                profile != null ? profile.getCustomerId() : null,
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                profile != null ? profile.getDateOfBirth() : null,
                profile != null ? profile.getGender() : null,
                profile != null ? profile.getPreferredLanguage() : null,
                profile != null ? profile.getOccupation() : null,
                roles,
                permissions,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
