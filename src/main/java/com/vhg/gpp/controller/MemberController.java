package com.vhg.gpp.controller;

import com.vhg.gpp.dto.member.CreateMemberRequest;
import com.vhg.gpp.dto.member.MemberDTO;
import com.vhg.gpp.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
@Tag(name = "Membros", description = "Gerenciamento de membros via API externa mockada")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @Operation(summary = "Criar membro", description = "Cria um membro via API externa e persiste localmente")
    public ResponseEntity<MemberDTO> createMember(@Valid @RequestBody CreateMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.createMember(request));
    }

    @GetMapping
    @Operation(summary = "Listar membros", description = "Lista todos os membros cadastrados localmente")
    public ResponseEntity<List<MemberDTO>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar membro por ID")
    public ResponseEntity<MemberDTO> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }
}
