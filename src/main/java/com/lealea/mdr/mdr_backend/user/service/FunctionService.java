package com.lealea.mdr.mdr_backend.user.service;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.user.model.FunctionGroupModel;
import com.lealea.mdr.mdr_backend.user.model.FunctionModel;
import com.lealea.mdr.mdr_backend.user.repository.FunctionGroupRepository;
import com.lealea.mdr.mdr_backend.user.repository.FunctionRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j            
@Service
public class FunctionService {

    @Autowired
    private FunctionRepository functionRepository;

    @Autowired
    private FunctionGroupRepository functionGroupRepository;

    /**
     * 取得所有功能，並區分功能群
     * 
     * @return List<FunctionModel>
     */
    public List<FunctionModel> getAllFunction() {
        try {
            Sort sort = Sort.by("functionGroupId", "sort").ascending();
            List<FunctionModel> result = functionRepository.findAll(sort);
            if (result != null && result.size() > 0) {
                return result;
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
        return null;
    }

    /**
     * 取得所有功能群，及底下的功能
     * 
     * @return List<FunctionGroupModel>
     */
    public List<FunctionGroupModel> getAllFunctionGroupAndFunction() throws Exception {
        Sort sort = Sort.by("sort").ascending();
        List<FunctionGroupModel> result = functionGroupRepository.findAll(sort);
        if (result == null || result.size() == 0) {
            return new ArrayList<>();
        }
        return result;
    }
}
