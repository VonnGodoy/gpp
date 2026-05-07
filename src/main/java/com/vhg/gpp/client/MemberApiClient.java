package com.vhg.gpp.client;

import com.vhg.gpp.dto.member.CreateMemberRequest;
import com.vhg.gpp.dto.member.ExternalMemberDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MemberApiClient {

    private final RestClient restClient;

    @Value("${app.mock-api.base-url}")
    private String baseUrl;

    public ExternalMemberDTO createMember(CreateMemberRequest request) {
        log.info("Criando membro na API externa: {}", request.name());
        return restClient.post()
                .uri(baseUrl + "/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ExternalMemberDTO.class);
    }

    public List<ExternalMemberDTO> getAllMembers() {
        log.info("Buscando todos os membros na API externa");
        return restClient.get()
                .uri(baseUrl + "/api/members")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public ExternalMemberDTO getMemberById(String externalId) {
        log.info("Buscando membro na API externa: {}", externalId);
        return restClient.get()
                .uri(baseUrl + "/api/members/{id}", externalId)
                .retrieve()
                .body(ExternalMemberDTO.class);
    }
}
