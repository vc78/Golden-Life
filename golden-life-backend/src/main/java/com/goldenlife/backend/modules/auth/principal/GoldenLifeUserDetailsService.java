package com.goldenlife.backend.modules.auth.principal;

import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GoldenLifeUserDetailsService implements UserDetailsService {

    private final UserAuthIntegrationService userAuthIntegrationService;

    public GoldenLifeUserDetailsService(UserAuthIntegrationService userAuthIntegrationService) {
        this.userAuthIntegrationService = userAuthIntegrationService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AuthUserSnapshot snapshot = userAuthIntegrationService.findByLoginIdentifier(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found for identifier"));
        return GoldenLifeUserPrincipal.fromSnapshot(snapshot, null);
    }
}
