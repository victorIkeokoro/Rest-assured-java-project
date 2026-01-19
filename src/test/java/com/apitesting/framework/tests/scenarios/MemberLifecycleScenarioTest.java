package com.apitesting.framework.tests.scenarios;

import com.apitesting.framework.client.PlatformApi;
import com.apitesting.framework.config.RuntimeConfig;
import com.apitesting.framework.config.RuntimeConfigLoader;
import com.apitesting.framework.domain.ErrorResponse;
import com.apitesting.framework.domain.member.CreateMemberRequest;
import com.apitesting.framework.domain.member.Member;
import com.apitesting.framework.domain.member.MemberStatus;
import com.apitesting.framework.domain.member.UpdateMemberRequest;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import java.util.List;

/** Demonstrates scenario-style tests that validate both contract and business behavior. */
public class MemberLifecycleScenarioTest {

    @Test
    public void memberOnboardingAndLifecycle() {
        RuntimeConfig cfg = RuntimeConfigLoader.load();
        PlatformApi api = new PlatformApi(cfg);

        Member created = api.members().create(CreateMemberRequest.builder()
                .name("Ada Lovelace")
                .email("ada@example.com")
                .build());

        Assertions.assertThat(created.getId()).isNotBlank();
        Assertions.assertThat(created.getStatus()).isEqualTo(MemberStatus.INVITED);

        Member fetched = api.members().get(created.getId());
        Assertions.assertThat(fetched.getEmail()).isEqualTo("ada@example.com");

        Member updated = api.members().update(created.getId(), UpdateMemberRequest.builder()
                .name("Ada L.")
                .status(MemberStatus.ACTIVE)
                .build());
        Assertions.assertThat(updated.getStatus()).isEqualTo(MemberStatus.ACTIVE);

        List<Member> members = api.members().list();
        Assertions.assertThat(members).extracting(Member::getId).contains(created.getId());

        api.members().delete(created.getId());

        Response getMissing = api.members().getRaw(created.getId());
        Assertions.assertThat(getMissing.statusCode()).isEqualTo(404);
        getMissing.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/error.json"));
        ErrorResponse er = getMissing.as(ErrorResponse.class);
        Assertions.assertThat(er.getError().getCode()).isEqualTo("NOT_FOUND");
    }

    @Test
    public void createMember_validationError_invalidEmail() {
        RuntimeConfig cfg = RuntimeConfigLoader.load();
        PlatformApi api = new PlatformApi(cfg);

        Response r = api.members().createRaw(CreateMemberRequest.builder()
                .name("Grace")
                .email("invalid-email")
                .build());

        Assertions.assertThat(r.statusCode()).isEqualTo(400);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/error.json"));
        ErrorResponse er = r.as(ErrorResponse.class);
        Assertions.assertThat(er.getError().getCode()).isEqualTo("VALIDATION_ERROR");
    }
}
