package com.fitroute.global.config;

import com.fitroute.domain.user.entity.User;
import com.fitroute.domain.user.entity.UserProfile;
import com.fitroute.domain.user.repository.UserProfileRepository;
import com.fitroute.domain.user.repository.UserRepository;
import com.fitroute.global.enums.ActivityLevel;
import com.fitroute.global.enums.DietStyle;
import com.fitroute.global.enums.ExerciseExperience;
import com.fitroute.global.enums.Gender;
import com.fitroute.global.enums.GoalType;
import com.fitroute.global.enums.UserRole;
import com.fitroute.global.util.Aes256Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 로컬/개발 환경 전용 — 앱 시작 시 테스트용 마스터 계정을 자동 생성한다.
 * 운영(prod) 프로파일에서는 동작하지 않는다.
 *
 * 로그인: master@fitroute.local / master1234
 */
@Slf4j
@Component
@Profile("!prod")
@RequiredArgsConstructor
public class MasterAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final Aes256Util aes256Util;

    private static final String MASTER_EMAIL = "master@fitroute.local";
    private static final String MASTER_PASSWORD = "master1234";

    @Override
    @Transactional
    public void run(String... args) {
        String emailHash = aes256Util.hash(MASTER_EMAIL);

        if (userRepository.existsByEmailHash(emailHash)) {
            log.info("[MasterAccount] 이미 존재 — 생성 생략");
            return;
        }

        User user = userRepository.save(User.builder()
                .encryptedEmail(aes256Util.encrypt(MASTER_EMAIL))
                .emailHash(emailHash)
                .password(passwordEncoder.encode(MASTER_PASSWORD))
                .role(UserRole.USER)
                .build());

        userProfileRepository.save(UserProfile.builder()
                .user(user)
                .height(175f)
                .weight(70f)
                .targetWeight(65f)
                .targetPeriod(90)
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1995, 1, 1))
                .activityLevel(ActivityLevel.MODERATELY_ACTIVE)
                .goalType(GoalType.WEIGHT_LOSS)
                .exerciseExperience(ExerciseExperience.BEGINNER)
                .dietStyle(DietStyle.BALANCED)
                .build());

        log.info("[MasterAccount] 생성 완료 — {} / {}", MASTER_EMAIL, MASTER_PASSWORD);
    }
}
