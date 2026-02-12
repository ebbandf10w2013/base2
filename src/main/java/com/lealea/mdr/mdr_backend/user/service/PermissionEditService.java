package com.lealea.mdr.mdr_backend.user.service;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.user.model.PermissionModel;
import com.lealea.mdr.mdr_backend.user.model.dto.PermissionEditDTO;
import com.lealea.mdr.mdr_backend.user.repository.FunctionRepository;
import com.lealea.mdr.mdr_backend.user.repository.PermissionRepository;
import com.lealea.mdr.mdr_backend.user.repository.RoleRepository;

@Service
public class PermissionEditService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private FunctionRepository functionRepository;

    /**
     * 更新權限
     * 
     * @return List<PermissionModel>
     */
    @Transactional(rollbackFor = Exception.class)
    public List<PermissionModel> updateByRoleId(PermissionEditDTO permissionEditDTO) throws Exception{

            String roleId = permissionEditDTO.getRoId();
            List<String> functionIdList = permissionEditDTO.getFunctionIdList();

            if (functionIdList == null) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "必填資料不得為空");
            }
            if (roleId == null || !roleRepository.existsById(roleId)) {
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
            }
            if (functionIdList.size() == 0) {
                permissionRepository.deleteByRoleId(roleId);
                return new ArrayList<PermissionModel>();
            }
            List<PermissionModel> result = new ArrayList<>();
            permissionRepository.deleteByRoleId(roleId);
            for (String functionId : functionIdList) {
                if (functionRepository.existsById(functionId)) {
                    PermissionModel permissionModel = new PermissionModel();
                    permissionModel.setRoleId(roleId);
                    permissionModel.setFunctionId(functionId);
                    permissionRepository.save(permissionModel);
                    result.add(permissionModel);
                }
            }
            return result;
    }

    /**
     * 取得某角色的權限
     * 
     * @return List<PermissionModel>
     */
    public Set<PermissionModel> getPermissionSetByRole(String roleId) throws Exception {

        if (!roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
        }
        Set<PermissionModel> result = permissionRepository.getPermissionSetByRoleId(roleId);
        if (result == null || result.size() == 0) {
            return new HashSet<>();
        }
        return result;

    }
}
