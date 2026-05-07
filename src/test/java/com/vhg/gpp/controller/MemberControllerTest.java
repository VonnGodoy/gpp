package com.vhg.gpp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vhg.gpp.dto.member.CreateMemberRequest;
import com.vhg.gpp.dto.member.MemberDTO;
import com.vhg.gpp.exception.ResourceNotFoundException;
import com.vhg.gpp.exception.handler.GlobalExceptionHandler;
import com.vhg.gpp.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MemberControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private MemberController memberController;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(memberController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /members - criar membro retorna 201")
    void createMember_returns201() throws Exception {
        CreateMemberRequest request = new CreateMemberRequest("Ana Souza", "funcionário");
        MemberDTO dto = new MemberDTO(1L, "ext-002", "Ana Souza", "funcionário");

        when(memberService.createMember(any())).thenReturn(dto);

        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Ana Souza"))
                .andExpect(jsonPath("$.role").value("funcionário"));
    }

    @Test
    @DisplayName("POST /members - nome em branco retorna 400")
    void createMember_blankName_returns400() throws Exception {
        String invalidBody = "{\"name\":\"\",\"role\":\"funcionário\"}";

        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    @DisplayName("POST /members - cargo em branco retorna 400")
    void createMember_blankRole_returns400() throws Exception {
        String invalidBody = "{\"name\":\"Ana\",\"role\":\"\"}";

        mockMvc.perform(post("/api/v1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /members - listar todos retorna 200")
    void getAllMembers_returns200() throws Exception {
        List<MemberDTO> members = List.of(
                new MemberDTO(1L, "ext-001", "Carlos", "gerente"),
                new MemberDTO(2L, "ext-002", "Ana", "funcionário")
        );
        when(memberService.getAllMembers()).thenReturn(members);

        mockMvc.perform(get("/api/v1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Carlos"))
                .andExpect(jsonPath("$[1].role").value("funcionário"));
    }

    @Test
    @DisplayName("GET /members/{id} - buscar por ID existente retorna 200")
    void getMemberById_found_returns200() throws Exception {
        MemberDTO dto = new MemberDTO(1L, "ext-001", "Carlos", "gerente");
        when(memberService.getMemberById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Carlos"));
    }

    @Test
    @DisplayName("GET /members/{id} - ID inexistente retorna 404")
    void getMemberById_notFound_returns404() throws Exception {
        when(memberService.getMemberById(99L))
                .thenThrow(new ResourceNotFoundException("Membro", 99L));

        mockMvc.perform(get("/api/v1/members/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.hint").exists());
    }
}
