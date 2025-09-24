package com.ducquyet.combine.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token,Integer> {
    Optional<JwtToken> findByJwt(String jwt);
    Optional<JwtToken> findByRefreshCode(String refreshCode);
    Optional<VerifyToken> findByVerifyCode(String verifyCode);
}
