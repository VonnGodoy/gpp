package com.vhg.gpp.dto.member;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExternalMemberDTO(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("role") String role
) {}
