package com.lealea.mdr.mdr_backend.user.service;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.user.model.PermissionModel;
import com.lealea.mdr.mdr_backend.user.model.RoleModel;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.dto.RoleEditDTO;
import com.lealea.mdr.mdr_backend.user.repository.PermissionRepository;
import com.lealea.mdr.mdr_backend.user.repository.RoleRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private UserRepository userRepository;

    /**
     * 取得無跨會別權限的角色
     * 
     * @return List<RoleModel>
     */
    public List<RoleModel> getRoleWithoutCrossManagement() throws Exception {
        List<RoleModel> allRole = getAllRole();
        if (allRole == null || allRole.size() == 0) {
            return new ArrayList<RoleModel>();
        }
        Iterator<RoleModel> iterator = allRole.iterator();
        while (iterator.hasNext()) {
            String roleId = iterator.next().getRoleId();
            Set<PermissionModel> pmSet = permissionRepository.getPermissionSetByRoleId(roleId);
            if (permissionService.isCrossManagementAllowed(pmSet)) {
                iterator.remove();
            }
        }
        return allRole;
    }

    /**
     * 取得所有角色
     * 
     * @return List<RoleModel>
     */
    public List<RoleModel> getAllRole() throws Exception {
        List<RoleModel> rmList = roleRepository.findAll();
        if (rmList == null || rmList.size() == 0) {
            return new ArrayList<RoleModel>();
        }
        return rmList;
    }

    /**
     * 新增角色
     * 
     * @return RoleModel
     */
    public RoleModel addRole(RoleEditDTO roleEditDTO) throws Exception {

        String roleId = roleEditDTO.getRoId();
        String roleName = roleEditDTO.getRoName();

        if (roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色已存在");
        }
        RoleModel roleModel = new RoleModel();
        roleModel.setRoleId(roleId);
        roleModel.setRoleName(roleName);
        RoleModel result = roleRepository.save(roleModel);
        return result;
    }

    /**
     * 編輯角色
     * 
     * @return RoleModel
     */
    public RoleModel editRole(RoleEditDTO roleEditDTO) throws Exception {

        String roleId = roleEditDTO.getRoId();
        String roleName = roleEditDTO.getRoName();
        if (!roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
        }
        RoleModel roleModel = roleRepository.findById(roleId).get();
        roleModel.setRoleName(roleName);
        RoleModel result = roleRepository.save(roleModel);
        return result;
    }

    /**
     * 移除角色
     * 
     * @return Boolean
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeRole(String roleId) throws Exception {

        if (!roleRepository.existsById(roleId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色不存在");
        }
        List<UserModel> userModelList = userRepository.getByRoleId(roleId);
        if (userModelList != null && userModelList.size() > 0) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "角色已被使用，請勿移除");
        }
        permissionRepository.deleteByRoleId(roleId);
        roleRepository.deleteById(roleId);
        return true;

    }

}
