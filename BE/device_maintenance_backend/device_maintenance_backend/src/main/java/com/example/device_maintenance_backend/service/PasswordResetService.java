package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.PasswordResetRequests;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.time.Instant;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PasswordResetService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ConcurrentHashMap<String, Challenge> challenges = new ConcurrentHashMap<>();
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final PasswordResetMailService mail;
    private final Clock clock;

    @org.springframework.beans.factory.annotation.Autowired
    public PasswordResetService(UserRepository users, PasswordEncoder passwords,
            PasswordResetMailService mail) {
        this(users, passwords, mail, Clock.systemUTC());
    }
    PasswordResetService(UserRepository users, PasswordEncoder passwords, PasswordResetMailService mail, Clock clock) {
        this.users=users; this.passwords=passwords; this.mail=mail; this.clock=clock;
    }
    private static class Challenge {
        final Long userId;
        final long version;
        final Instant expires;
        final String otp;
        int attempts;
        String resetToken;
        boolean used;
        Challenge(Long userId, long version, Instant expires, String otp) {
            this.userId=userId; this.version=version; this.expires=expires; this.otp=otp;
        }
    }
    public record Started(String challengeId, int expiresInSeconds) { }
    public record Verified(String resetToken) {
        @Override public String toString() { return "PasswordResetVerified"; }
    }

    @Transactional(readOnly=true)
    public Started start(String identifier) {
        challenges.entrySet().removeIf(entry -> !clock.instant().isBefore(entry.getValue().expires));
        if (challenges.size()>=1000) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Please try again later");
        String value=identifier.strip();
        var account=(value.contains("@") ? users.findByEmail(value) : users.findByUserName(value))
                .filter(user -> !user.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Username or email does not exist"));
        if (!account.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account is inactive");
        }
        String id=UUID.randomUUID().toString();
        String otp=String.format(Locale.ROOT,"%06d",RANDOM.nextInt(1_000_000));
        // Send before publishing the challenge so SMTP failures leave no usable recovery session.
        mail.sendOtp(account.getEmail(),account.getFullName(),otp);
        challenges.put(id,new Challenge(account.getUserId(),account.getTokenVersion(),
                clock.instant().plusSeconds(300),otp));
        return new Started(id,300);
    }
    public Verified verify(PasswordResetRequests.Verify request) {
        var challenge=requireChallenge(request.challengeId());
        synchronized(challenge) {
            checkActive(challenge);
            if (challenge.resetToken!=null) throw invalid();
            if (challenge.attempts>=5) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"OTP attempt limit reached");
            challenge.attempts++;
            if (!challenge.otp.equals(request.otp()) || challenge.userId==null) throw invalid();
            challenge.resetToken=UUID.randomUUID().toString();
            return new Verified(challenge.resetToken);
        }
    }
    @Transactional
    public void complete(PasswordResetRequests.Complete request) {
        var challenge=requireChallenge(request.challengeId());
        synchronized(challenge) {
            checkActive(challenge);
            if (challenge.resetToken==null || !challenge.resetToken.equals(request.resetToken()) || challenge.userId==null) throw invalid();
            if (!request.newPassword().equals(request.confirmPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password confirmation does not match");
            }
            var user=users.findForUpdate(challenge.userId).filter(account -> account.isActive()
                    && account.getTokenVersion()==challenge.version).orElseThrow(this::invalid);
            if (passwords.matches(request.newPassword(),user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,"New password must differ from old password");
            }
            user.changePassword(passwords.encode(request.newPassword()));
            users.saveAndFlush(user);
            challenge.used=true;
            challenges.remove(request.challengeId(),challenge);
        }
    }
    private Challenge requireChallenge(String id) {
        var result=challenges.get(id);
        if (result==null) throw invalid();
        return result;
    }
    private void checkActive(Challenge value) {
        if (value.used || !clock.instant().isBefore(value.expires)) throw invalid();
    }
    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or expired recovery information");
    }
}
