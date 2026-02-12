package com.lealea.mdr.mdr_backend.systemParameter.contorller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.other.model.dto.NormalResponseDTO;
import com.lealea.mdr.mdr_backend.systemParameter.Model.SysParaCodeModel;
import com.lealea.mdr.mdr_backend.systemParameter.service.SystemParameterAllService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/${spring.application.name}/api/system-parameter")
@SecurityRequirement(name = "bearerAuth")
public class SystemParameterController {

    @Autowired
    private SystemParameterAllService systemParameterAllService;

    @GetMapping("/list/{type}")
    public ResponseEntity<?> findListByType(@PathVariable(name = "type") String type) {
        NormalResponseDTO normalResponseDTO = new NormalResponseDTO();
        try {
            List<SysParaCodeModel> result = systemParameterAllService.getList(type);
            normalResponseDTO.setData(result);
            normalResponseDTO.setMessage("查詢成功");
            return ResponseEntity.ok(normalResponseDTO);
        } catch (MyResponseException e) {
            throw e;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤");
        }
    }
    
}
