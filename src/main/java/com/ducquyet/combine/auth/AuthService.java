package com.ducquyet.combine.auth;

import com.ducquyet.combine.auth.requestDto.AuthenticationRequest;
import com.ducquyet.combine.auth.requestDto.RegistrationRequest;
import com.ducquyet.combine.auth.responseDto.AuthenticationResponse;
import com.ducquyet.combine.auth.responseDto.RegistrationResponse;
import com.ducquyet.combine.email.EmailTemplateEnum;
import com.ducquyet.combine.email.impl.EmailServiceImpl;
import com.ducquyet.combine.exception.DataNotFoundException;
import com.ducquyet.combine.exception.TokenNotValidException;
import com.ducquyet.combine.file.FileStorageController;
import com.ducquyet.combine.file.FileStorageService;
import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.role.RoleEnum;
import com.ducquyet.combine.role.RoleRepository;
import com.ducquyet.combine.security.impl.JwtServiceImpl;
import com.ducquyet.combine.token.*;
import com.ducquyet.combine.user.User;
import com.ducquyet.combine.user.UserMapper;
import com.ducquyet.combine.user.UserRedis;
import com.ducquyet.combine.user.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.File;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtServiceImpl jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TokenRepository tokenRepository;
    private final FileStorageService fileStorageService;
    private final EmailServiceImpl emailService;
    private final TokenMapper tokenMapper;
    private final UserMapper userMapper;
    private final String LOCATION = "src/main/resources/static/";
    @Value("${spring.security.JWT.expiration}")
    private long jwtExpiration;
    @Value("${spring.security.JWT.refreshToken.expiration}")
    private long refreshTokenExpiration;
    @Value("${spring.mail.verify.token.expiration}")
    private long verifyExpiration;
    @Value("${spring.mail.verify.token.length}")
    private int length;

    AuthenticationResponse authenticate(AuthenticationRequest  request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
//        Convert to UserDetails
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//        Convert to UserRedis to get id
        UserRedis userRedis=(UserRedis) authentication.getPrincipal();
//        Convert to User
        User existedUser=new User(userDetails);
        existedUser.setId(userRedis.getId());
//         Generate and save jwt token
        JwtToken token=createAndSaveJwtToken(existedUser);
        return new AuthenticationResponse(token);
    }
    @Transactional
    public RegistrationResponse register(RegistrationRequest request) throws MessagingException {
        boolean usernameExist = userRepository.existsByUsername(request.getUsername());
        if (usernameExist) {
            throw new IllegalArgumentException("Username has been exist");
        }
        Role userRole = roleRepository.findByRole(RoleEnum.USER)
                .orElseThrow(() -> new DataNotFoundException("Role User not initial"));
        // Create User Entity
        User registeredUser = userMapper.toUser(request);
        registeredUser.setRoles(Set.of(userRole));
        // Storage avatar file
        Path avatarPath = fileStorageService.store(request.getAvatar());
        registeredUser.setAvatar(avatarPath.getFileName().toString());
        String avatarUri = this.toUri(avatarPath.getFileName().toString());
        registeredUser.setAvatarUri(avatarUri);
        userRepository.save(registeredUser);
        // Create User registration response
        var registrationResponse = userMapper.toRegistrationResponse(registeredUser);
        registrationResponse.setActiveExpiration(LocalDateTime.now()
                .plus(verifyExpiration, ChronoUnit.MILLIS));
        // Send email to activate account
        VerifyToken verifyToken = generateAndSaveVerifyToken(registeredUser);
//        Send HTML with embedded file
        emailService.sendHtmlWithEmbeddedFile(registeredUser.getEmail(), verifyToken.getVerifyCode(), registeredUser,avatarPath.toFile(), EmailTemplateEnum.ACTIVATION_ACCOUNT);
        return registrationResponse;
    }

    VerifyToken generateAndSaveVerifyToken(User user) {
        String verifyCode = generateVerifyCode(this.length);
        VerifyToken verifyToken = tokenMapper.toVerifyToken(verifyCode, verifyExpiration, user);
        tokenRepository.save(verifyToken);
        return verifyToken;
    }

    private String generateVerifyCode(int length) {
        String characters = "0123456789";
        StringBuilder verifyCode = new StringBuilder();
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(characters.length());
            verifyCode.append(characters.charAt(randomIndex));
        }
        return verifyCode.toString();
    }

    @Transactional
    String activateAccount(String verifyCode) {
        VerifyToken verifyToken = getVerifyToken(verifyCode);
        User user = verifyToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);
        verifyToken.setVerifiedAt(LocalDateTime.now());
        tokenRepository.save(verifyToken);
        return "Activate account: " + user.getUsername() + " successfully";
    }

    private VerifyToken getVerifyToken(String verifyCode) {
        Optional<VerifyToken> verifyToken = tokenRepository.findByVerifyCode(verifyCode);
        // Validate token
        if (verifyToken.isEmpty()) {
            throw new IllegalArgumentException("Verify Token not exist");
        }
        if (verifyToken.get().getExpiration().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Verify Token expired");
        }
        return verifyToken.get();
    }

    private String toUri(String filename) {
        return MvcUriComponentsBuilder.fromMethodName(FileStorageController.class, "readFileAsBytes", filename)
                .build()
                .toUri().toString();
    }

    public AuthenticationResponse refreshToken(String refreshCode) {
        var token=tokenRepository.findByRefreshCode(refreshCode);
        if(token.isEmpty() || !isTokenExpired(token.get())) {
            throw new TokenNotValidException("Refresh token has been expired or not exist");
        }

        // Generate and save new refresh token and new jwt
        // add new jwt
        JwtToken newToken=createAndSaveJwtToken(token.get().getUser());
        // Delete old token
        tokenRepository.delete(token.get());
        return new AuthenticationResponse(newToken.getJwt(),newToken.getRefreshCode());
    }
    private boolean isTokenExpired(Token token) {
        return token.getExpiration().isBefore(LocalDateTime.now());
    }
    public JwtToken createAndSaveJwtToken(User user) {
//        Create information for Jwt Token
        Map<String,Object> extraClaims=new HashMap<>();
        List<String> authorities=user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        extraClaims.put("authorities",authorities);
        String jwt = jwtService.generateToken(user,extraClaims,jwtExpiration);
        JwtToken jwtToken = tokenMapper.toJwtToken(jwt,user, jwtExpiration);
//         Generate and save refresh token
        String refreshCode= UUID.randomUUID().toString();
        jwtToken.setRefreshCode(refreshCode);
        jwtToken.setRefreshCodeExpiration(LocalDateTime.now().plus(refreshTokenExpiration,ChronoUnit.MILLIS));
        tokenRepository.save(jwtToken);
        return jwtToken;
    }
}
