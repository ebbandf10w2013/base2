package com.lealea.mdr.mdr_backend.user.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;
import com.lealea.mdr.mdr_backend.user.model.RoleModel;
import com.lealea.mdr.mdr_backend.user.model.dto.RoleEditDTO;
import com.lealea.mdr.mdr_backend.user.service.RoleService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/asset_system_backend/api/role-edit")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class RoleEditController {

    @Autowired
    private RoleService roleService;

    @PostMapping("/add")
    public ResponseEntity<?> getAllrole(@RequestBody @Valid RoleEditDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            RoleModel result = roleService.addRole(body);
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "新增失敗");
            } else {
                normalResponseDTO.setData(result);
                normalResponseDTO.setMessage("新增成功");
                return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
            }
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @PutMapping("")
    public ResponseEntity<?> roleEdit(@RequestBody @Valid RoleEditDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            RoleModel result = roleService.editRole(body);
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "修改失敗");
            }
            normalResponseDTO.setMessage("修改成功 " + body.getMessage());
            normalResponseDTO.setData(result);
            return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @DeleteMapping("/remove/{roleId}")
    public ResponseEntity<?> associationRemove(@PathVariable(name = "roleId") String roleId) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            Boolean result = roleService.removeRole(roleId);
            if (result == null || !result) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "移除失敗");
            }
            normalResponseDTO.setMessage("移除成功");
            normalResponseDTO.setData(result);
            return ResponseEntity.ok().body(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }
}
