package com.lealea.mdr.mdr_backend.user.repository.dao;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import com.lealea.mdr.mdr_backend.user.model.PermissionModel;
import com.lealea.mdr.mdr_backend.user.model.RoleModel;
import com.lealea.mdr.mdr_backend.user.model.UserModel;

import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class UserDAO {

    @PersistenceContext
    private Session session;

    public Session getSession() {
        return this.session;
    }

    public List<UserModel> getUserByAssociationId(String associationId, String orderColumn) {
        try {
            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<UserModel> query = builder.createQuery(UserModel.class);
            Root<UserModel> root = query.from(UserModel.class);
            query = query.where(builder.equal(root.get("associationId"), associationId));
            if (orderColumn != null) {
                query = query.orderBy(builder.asc(root.get(orderColumn)));
            }
            TypedQuery<UserModel> typedQuery = session.createQuery(query);
            List<UserModel> resultList = typedQuery.getResultList();
            return resultList;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<UserModel> getUserByAssociationIdAndFunctionId(String associationId, String functionId) {
        CriteriaBuilder builder = session.getCriteriaBuilder();
        CriteriaQuery<UserModel> query = builder.createQuery(UserModel.class);
        Root<UserModel> root = query.from(UserModel.class);
        Join<UserModel, RoleModel> joinRole = root.join("roleModel", JoinType.LEFT);
        Join<RoleModel, PermissionModel> joinPermission = joinRole.join("permissionModel", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();
        if (associationId != null && !"".equals(associationId)) {
            predicates.add(builder.equal(root.get("associationId"), associationId));
        }
        if (functionId != null) {
            predicates.add(builder.equal(joinPermission.get("functionId"), functionId));
        }

        // 將 predicates 列表轉換為一個 Predicate 陣列，並將這個陣列作為條件添加到了你的查詢中
        query = query.where(predicates.toArray(new Predicate[0]));
        query.select(root);
        TypedQuery<UserModel> typeQuery = this.getSession().createQuery(query);
        List<UserModel> result = typeQuery.getResultList();
        return result;
    }

}
