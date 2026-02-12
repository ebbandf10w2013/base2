package com.lealea.mdr.mdr_backend.systemParameter.service;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.systemParameter.Model.SysParaCodeModel;
import com.lealea.mdr.mdr_backend.systemParameter.repository.SysParaCodeRepository;

@Service
public class SystemParameterAllService {

    @Autowired
    private SysParaCodeRepository sysParaCodeRepository;
    
    /**
     * 取得列表() 前端傳參數
     * 
     * @return List<SysParaCodeModel>
     */
    public List<SysParaCodeModel> getList(String type) throws Exception {
        List<SysParaCodeModel> result = sysParaCodeRepository.getByTypeOrderByCode(type);
        return result;
    }
}
