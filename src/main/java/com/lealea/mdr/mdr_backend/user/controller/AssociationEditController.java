package com.lealea.mdr.mdr_backend.user.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;
import com.lealea.mdr.mdr_backend.user.model.AssociationDetailsModel;
import com.lealea.mdr.mdr_backend.user.model.dto.AssociationEditDTO;
import com.lealea.mdr.mdr_backend.user.model.dto.AssociationEnableSwitchDTO;
import com.lealea.mdr.mdr_backend.user.service.AssociationService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/asset_system_backend/api/association-edit")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class AssociationEditController {

    @Autowired
    private AssociationService associationService;

    @PostMapping("/add")
    public ResponseEntity<?> associationAdd(@RequestBody @Valid AssociationEditDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            AssociationDetailsModel result = associationService.addAssociation(body);
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "新增失敗");
            }
            normalResponseDTO.setData(result);
            normalResponseDTO.setMessage("新增成功");
            return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }

    }

    @PutMapping("")
    public ResponseEntity<?> associationEdit(@RequestBody @Valid AssociationEditDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            AssociationDetailsModel result = associationService.editAssociation(body);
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

    @PutMapping("/enable-switch")
    public ResponseEntity<?> enableSwitch(@RequestBody @Valid AssociationEnableSwitchDTO body) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            AssociationDetailsModel result = associationService.enableSwitch(body.getAssociationId(), body.getEnable());
            if (result == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "更新失敗");
            } else {
                normalResponseDTO.setData(result);
                normalResponseDTO.setMessage("更新成功");
                return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
            }
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @DeleteMapping("/remove/{associationId}")
    public ResponseEntity<?> associationRemove(@PathVariable(name = "associationId") String associationId) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            Boolean result = associationService.removeAssociation(associationId);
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

    @GetMapping("/list")
    public ResponseEntity<?> findAssociationList() {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            List<AssociationDetailsModel> result = associationService.getAllAssociation();
            normalResponseDTO.setMessage("查詢會別成功");
            normalResponseDTO.setData(result);
            return ResponseEntity.ok().body(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }

    @GetMapping("/{associationId}")
    public ResponseEntity<?> findByassociationIdId(@PathVariable(name = "associationId") String associationId) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            AssociationDetailsModel result = associationService.getByAssociationId(associationId);
            normalResponseDTO.setData(result);
            normalResponseDTO.setMessage("查詢成功");
            return new ResponseEntity<>(normalResponseDTO, HttpStatus.OK);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }
}
