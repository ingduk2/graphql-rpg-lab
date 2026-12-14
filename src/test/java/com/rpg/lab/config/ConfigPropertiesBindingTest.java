package com.rpg.lab.config;

import com.rpg.lab.testsupport.IntegrationTest;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@IntegrationTest
@RequiredArgsConstructor
public class ConfigPropertiesBindingTest {

    private final AdminProperties adminProperties;
    private final JwtProperties jwtProperties;

    @Test
    @DisplayName("설정 파일의 값이 Properties record에 바인딩된다")
    void test1() {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(adminProperties.name()).isNotBlank();
            softly.assertThat(adminProperties.password()).isNotBlank();
            softly.assertThat(jwtProperties.secret()).isNotBlank();
            softly.assertThat(jwtProperties.expiration()).isNotNull();
        });
    }
}
