package com.ducquyet.combine.user;

import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.token.Token;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(User.class)
public class User_ {
    public static volatile SingularAttribute<User,Integer> id;
    public static volatile SingularAttribute<User,String> username;
    public static volatile SingularAttribute<User,String> email;
    public static volatile ListAttribute<User, Role> roles;
    public static volatile ListAttribute<User, Token> tokens;
}
