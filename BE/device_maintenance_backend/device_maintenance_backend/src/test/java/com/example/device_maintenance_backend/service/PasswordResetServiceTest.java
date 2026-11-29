package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.PasswordResetRequests;
import com.example.device_maintenance_backend.entity.User;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {
    @Test void expiredChallengesRejectOtpAndReset() {
        var users=mock(UserRepository.class);
        var clock=mock(Clock.class);
        var user=mock(User.class);
        when(user.isActive()).thenReturn(true);when(user.getUserId()).thenReturn(101L);
        when(users.findByUserName("alice")).thenReturn(Optional.of(user));
        Instant now=Instant.parse("2026-01-01T00:00:00Z");
        when(clock.instant()).thenReturn(now);
        var service=new PasswordResetService(users,mock(PasswordEncoder.class),true,clock);
        String challenge=service.start("alice").challengeId();
        var verified=service.verify(new PasswordResetRequests.Verify(challenge,"123456"));
        when(clock.instant()).thenReturn(now.plusSeconds(301));
        assertThatThrownBy(()->service.verify(new PasswordResetRequests.Verify(challenge,"123456"))).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(()->service.complete(new PasswordResetRequests.Complete(challenge,verified.resetToken(),"NewPassword123","NewPassword123"))).isInstanceOf(ResponseStatusException.class);
        verify(users,never()).findForUpdate(anyLong());
    }
    @Test void disabledDemoCannotStartRecovery() {
        var users=mock(UserRepository.class);
        var service=new PasswordResetService(users,mock(PasswordEncoder.class),false,Clock.systemUTC());
        assertThatThrownBy(()->service.start("alice")).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(users);
    }
}
