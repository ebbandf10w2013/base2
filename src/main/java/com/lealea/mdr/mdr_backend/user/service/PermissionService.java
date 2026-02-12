package com.lealea.mdr.mdr_backend.user.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.security.JwtService;
import com.lealea.mdr.mdr_backend.user.model.FunctionGroupModel;
import com.lealea.mdr.mdr_backend.user.model.FunctionModel;
import com.lealea.mdr.mdr_backend.user.model.PermissionModel;
import com.lealea.mdr.mdr_backend.user.model.dto.PermissionFunctionDTO;
import com.lealea.mdr.mdr_backend.user.repository.FunctionGroupRepository;
import com.lealea.mdr.mdr_backend.user.repository.FunctionRepository;
import com.lealea.mdr.mdr_backend.user.repository.PermissionRepository;
import com.lealea.mdr.mdr_backend.user.repository.RoleRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PermissionService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private FunctionRepository functionRepository;

    @Autowired
    private FunctionGroupRepository functionGroupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Value("${CROSS_MANAGEMENT}")
    private String CROSS_MANAGEMENT;

    /**
     * 取得使用者授權的功能群與功能
     * 
     * @return List<PermissionFunctionDTO>
     */
    @Transactional
    public List<PermissionFunctionDTO> getFunctionGroupListAndFunctionListByUserId(String userId) throws Exception {
        List<PermissionFunctionDTO> result = new ArrayList<>();
        if (!userRepository.existsById(userId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "使用者不存在");
        }
        String roleId = userRepository.findById(userId).get().getRoleId();
        Set<PermissionModel> permissionModelSet = roleRepository.findById(roleId).get().getPermissionModel();
        List<FunctionGroupModel> allfunctionGroupModel = functionGroupRepository.findAll();

        for (FunctionGroupModel functionGroupModel : allfunctionGroupModel) {
            PermissionFunctionDTO permissionFunctionDTO = new PermissionFunctionDTO();
            permissionFunctionDTO.setFunctionGroupModel(functionGroupModel);
            permissionFunctionDTO.setFunctionModelList(new ArrayList<FunctionModel>());
            result.add(permissionFunctionDTO);
        }

        for (PermissionModel permissionModel : permissionModelSet) {
            String functionId = permissionModel.getFunctionId();
            FunctionModel functionModel = functionRepository.findById(functionId).get();
            for (PermissionFunctionDTO permissionFunctionDTO : result) {
                if (permissionFunctionDTO.getFunctionGroupModel().getFunctionGroupId()
                        .equals(functionModel.getFunctionGroupId())) {
                    permissionFunctionDTO.getFunctionModelList().add(functionModel);
                }
            }
        }
        return result;
    }

    /**
     * 取得使用者授權的permission
     * 
     * @return Set<PermissionModel>
     */
    public Set<PermissionModel> getPermissionSetByUserId(String userId) {
        try {
            String roleId = userRepository.findById(userId).get().getRoleId();
            Set<PermissionModel> permissionModelSet = roleRepository.findById(roleId).get().getPermissionModel();
            if (permissionModelSet != null && permissionModelSet.size() > 0) {
                return permissionModelSet;
            }
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;
        }
        return null;
    }

    /**
     * 是否取得跨會管理授權
     * 
     * @return Boolean
     */
    public Boolean isCrossManagementAllowed(Set<PermissionModel> permissionModelSet) {
        try {
            for (PermissionModel permissionModel : permissionModelSet) {
                if (CROSS_MANAGEMENT.equals(permissionModel.getFunctionId())) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return false;
        }
    }

    /**
     * 是否取得某功能授權
     * 
     * @return Boolean
     */
    public Boolean functionCheckPermission(String functionId) throws Exception {
        if (!functionRepository.existsById(functionId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "功能不存在");
        }
        String roleId = new JwtService().getUserDetails().getRoleId();
        Set<PermissionModel> permissionSetByRoleId = permissionRepository.getPermissionSetByRoleId(roleId);
        if (permissionSetByRoleId != null && permissionSetByRoleId.size() > 0) {
            for (PermissionModel pm : permissionSetByRoleId) {
                if (pm.getFunctionId().equals(functionId)) {
                    return true;
                }
            }
        }
        return false;
    }

}
