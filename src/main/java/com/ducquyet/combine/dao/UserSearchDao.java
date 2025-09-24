package com.ducquyet.combine.dao;

import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.user.User;
import com.ducquyet.combine.user.User_;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.type.EntityType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserSearchDao {
    @PersistenceContext
    private final EntityManager entityManager;
    public Optional<User> searchByUsername(String username) {
        var builder=entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query=builder.createQuery(User.class);
        var userRoot=query.from(User.class);
        Predicate usernamePredicate=builder.equal(userRoot.get(User_.username),username);
        query.select(userRoot).where(usernamePredicate);
        TypedQuery<User> result= entityManager.createQuery(query);
        if(result.getResultList().isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.getSingleResult());
        }
    }
    public Optional<User> searchByEmail(String email) {
        var builder=entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query=builder.createQuery(User.class);
        Root<User> userRoot=query.from(User.class);
        Predicate emailPredicate=builder.equal(userRoot.get(User_.email),email);
        TypedQuery<User> result= entityManager.createQuery(query);
        if(result.getResultList().isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.getSingleResult());
        }
    }
    public Boolean existByUsername(String username) {
        Optional<User> user=searchByUsername(username);
        return user.isPresent();
    }
    public Boolean existByEmail(String email) {
        Optional<User> user=searchByEmail(email);
        return user.isPresent();
    }
}