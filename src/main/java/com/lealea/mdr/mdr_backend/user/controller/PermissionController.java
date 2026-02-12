package com.lealea.mdr.mdr_backend.user.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.PermissionFunctionDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.UserIdDTO;
import com.lealea.mdr.mdr_backend.user.service.PermissionService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/asset_system_backend/api/permission")
@SecurityRequirement(name = "bearerAuth")
public class PermissionController {

  @Autowired
  private PermissionService permissionService;

  @PostMapping("/all-permission")
  public ResponseEntity<?> findAllPermission(@RequestBody UserIdDTO body) {
    NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
    try {
      List<PermissionFunctionDTO> result = permissionService.getFunctionGroupListAndFunctionListByUserId(body.getUserId());
      if (result == null) {
        throw new MyResponseException(HttpStatus.BAD_REQUEST, "查詢失敗");
      }
      normalResponseDTO.setMessage("查詢成功");
      normalResponseDTO.setData(result);
      return ResponseEntity.ok().body(normalResponseDTO);
    } catch (MyResponseException e) {
      throw e;
    } catch (Exception e) {
      log.error(e.getLocalizedMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
    }
  }

  @GetMapping("/page-check-permission/{functionId}")
  public ResponseEntity<?> pageCheckPermission(@PathVariable(name = "functionId") String functionId) {
    NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
    try {
      Boolean result = permissionService.functionCheckPermission(functionId);
      if (result == null) {
        throw new MyResponseException(HttpStatus.BAD_REQUEST, "查詢失敗");
      }
      if (result) {
        normalResponseDTO.setMessage("有權限");
      } else {
        normalResponseDTO.setMessage("無權限");
      }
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
