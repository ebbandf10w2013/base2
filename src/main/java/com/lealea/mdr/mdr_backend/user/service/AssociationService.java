package com.lealea.mdr.mdr_backend.user.service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;
import com.lealea.mdr.mdr_backend.user.model.AssociationDetailsModel;
import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.model.dto.AssociationEditDTO;
import com.lealea.mdr.mdr_backend.user.repository.AssociationDetailsRepository;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;
import com.lealea.mdr.mdr_backend.util.VerifyUtil;

@Service
public class AssociationService {

    @Autowired
    private AssociationDetailsRepository associationDetailsRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 取得所有會別
     * 
     * @return List<AssociationDetailsModel>
     */
    public List<AssociationDetailsModel> getAllAssociation() throws Exception {

        Sort bySort = Sort.by("sort").ascending();
        List<AssociationDetailsModel> result = associationDetailsRepository.findAll(bySort);
        if (result == null || result.size() == 0) {
            return new ArrayList<AssociationDetailsModel>();
        }
        return result;
    }

    public List<AssociationDetailsModel> getAllEnableAssociation() throws Exception {

        Sort bySort = Sort.by("sort").ascending();
        List<AssociationDetailsModel> result = associationDetailsRepository.findAll(bySort);
        result = result.stream().filter(association -> "Y".equals(association.getEnable())).collect(Collectors.toList());
        if (result == null || result.size() == 0) {
            return new ArrayList<AssociationDetailsModel>();
        }
        return result;
    }

    /**
     * 取得某一會別
     * 
     * @return List<AssociationDetailsModel>
     */
    public List<AssociationDetailsModel> getAssociationById(String associationId) throws Exception {

        List<AssociationDetailsModel> result = new ArrayList<>();
        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        AssociationDetailsModel associationDetailsModel = associationDetailsRepository.findById(associationId).get();
        result.add(associationDetailsModel);
        return result;
    }

    /**
     * 取得某一會別
     * 
     * @return AssociationDetailsModel
     */
    public AssociationDetailsModel getByAssociationId(String associationId) throws Exception {

        if (associationId == null || !associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        AssociationDetailsModel associationDetailsModel = associationDetailsRepository.findById(associationId).get();
        return associationDetailsModel;
    }

    /**
     * 新增會別
     * 
     * @return AssociationDetailsModel
     */
    public AssociationDetailsModel addAssociation(AssociationEditDTO associationEditDTO) throws Exception {

        String associationId = associationEditDTO.getAssociationId();
        String businessId = associationEditDTO.getBusinessId();

        if (associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別已存在");
        }
        if (businessId != null && !"".equals(businessId) && !VerifyUtil.taiwanCompanyIdVerify(businessId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "非有效統一編號");
        }

        Integer count = Math.toIntExact(associationDetailsRepository.count());
        AssociationDetailsModel associationDetailsModel = new AssociationDetailsModel();
        associationDetailsModel.setAssociationId(associationId);
        associationDetailsModel.setAssociationName(associationEditDTO.getAssociationName());
        associationDetailsModel.setEnable(associationEditDTO.getEnable());
        associationDetailsModel.setSort(count + 1);
        associationDetailsModel.setBusinessId(businessId);
        associationDetailsModel.setTel(associationEditDTO.getTel());
        associationDetailsModel.setCity(associationEditDTO.getCity());
        associationDetailsModel.setDistrict(associationEditDTO.getDistrict());
        associationDetailsModel.setZipCode(associationEditDTO.getZipCode());
        associationDetailsModel.setAddress(associationEditDTO.getAddress());
        associationDetailsModel.setCommitteeChairName(associationEditDTO.getCommitteeChairName());
        associationDetailsModel.setTaxNum(associationEditDTO.getTaxNum());
        associationDetailsModel.setAssociationPrefix(associationEditDTO.getAssociationPrefix());
        AssociationDetailsModel result = associationDetailsRepository.save(associationDetailsModel);
        return result;
    }

    /**
     * 編輯會別
     * 
     * @return AssociationDetailsModel
     */
    public AssociationDetailsModel editAssociation(AssociationEditDTO associationEditDTO) throws Exception {

        String associationId = associationEditDTO.getAssociationId();
        String businessId = associationEditDTO.getBusinessId();

        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        if (businessId != null && !"".equals(businessId) && !VerifyUtil.taiwanCompanyIdVerify(businessId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "非有效統一編號");
        }

        AssociationDetailsModel associationDetailsModel = associationDetailsRepository.findById(associationId).get();
        associationDetailsModel.setAssociationName(associationEditDTO.getAssociationName());
        associationDetailsModel.setBusinessId(businessId);
        associationDetailsModel.setTel(associationEditDTO.getTel());
        associationDetailsModel.setCity(associationEditDTO.getCity());
        associationDetailsModel.setDistrict(associationEditDTO.getDistrict());
        associationDetailsModel.setZipCode(associationEditDTO.getZipCode());
        associationDetailsModel.setAddress(associationEditDTO.getAddress());
        associationDetailsModel.setCommitteeChairName(associationEditDTO.getCommitteeChairName());
        associationDetailsModel.setTaxNum(associationEditDTO.getTaxNum());
        associationDetailsModel.setAssociationPrefix(associationEditDTO.getAssociationPrefix());
        AssociationDetailsModel result = associationDetailsRepository.save(associationDetailsModel);
        return result;
    }

    /**
     * 啟用或停用會別
     * 
     * @return AssociationDetailsModel
     */
    @Transactional(rollbackFor = Exception.class)
    public AssociationDetailsModel enableSwitch(String associationId, String enable) throws Exception {
        if (associationId == null || enable == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "必填資料不得為空");
        }
        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        AssociationDetailsModel associationDetailsModel = associationDetailsRepository.findById(associationId).get();
        switch (enable) {
            case "Y":
                associationDetailsModel.setEnable(enable);
                break;
            case "N":
                associationDetailsModel.setEnable(enable);
                break;
            default:
                throw new MyResponseException(HttpStatus.BAD_REQUEST, "狀態碼不存在");
        }
        AssociationDetailsModel result = associationDetailsRepository.save(associationDetailsModel);
        return result;
    }

    /**
     * 移除會別
     * 
     * @return Boolean
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeAssociation(String associationId) throws Exception {

        if (!associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        List<UserModel> userModelList = userRepository.getByAssociationId(associationId);
        if (userModelList != null && userModelList.size() > 0) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別已被使用，無法移除");
        }
        associationDetailsRepository.deleteById(associationId);
        return true;
    }
    
    /**
     * 用id取得name
     * 
     * @return String
     */
    public String getAssociationNameById(String associationId) throws Exception {

        if (associationId == null || !associationDetailsRepository.existsById(associationId)) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "會別不存在");
        }
        AssociationDetailsModel associationDetailsModel = associationDetailsRepository.findById(associationId).get();
        return associationDetailsModel.getAssociationName();
    }
}
