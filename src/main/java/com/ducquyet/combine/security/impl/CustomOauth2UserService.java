package com.ducquyet.combine.security.impl;

import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.role.RoleEnum;
import com.ducquyet.combine.role.RoleRepository;
import com.ducquyet.combine.user.AuthenticationType;
import com.ducquyet.combine.user.User;
import com.ducquyet.combine.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomOauth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User=super.loadUser(userRequest);
        return processOauth2User(userRequest,oAuth2User);
    }
    private OAuth2User processOauth2User(OAuth2UserRequest userRequest, OAuth2User oAuth2User) {
        if(userRepository.existsByProviderId(oAuth2User.getName())) {
            return oAuth2User;
        }
        createAndSaveUser(userRequest,oAuth2User);
        return oAuth2User;
    }
    private void createAndSaveUser(OAuth2UserRequest userRequest,OAuth2User oAuth2User) {
        User newUser;
        String oauth2ClientName=userRequest.getClientRegistration().getRegistrationId();
        if(oauth2ClientName.equals(AuthenticationType.GOOGLE.name().toLowerCase())) {
            newUser=createUserWithGoogle(oAuth2User);
        } else {
            newUser=createUserWithGithub(oAuth2User);
        }
        Role userRole=roleRepository.findByRole(RoleEnum.USER).orElseThrow();
        newUser.setRoles(Set.of(userRole));
        userRepository.save(newUser);
    }
    private User createUserWithGoogle(OAuth2User oauth2User) {
        return User.builder()
                .avatarUri(oauth2User.getAttribute("picture"))
                .email(oauth2User.getAttribute("email"))
                .authenticationType(AuthenticationType.GOOGLE)
                .providerId(oauth2User.getName())
                .username(oauth2User.getName())
                .isEnabled(true)
                .build();
    }
    private User createUserWithGithub(OAuth2User oauth2User) {
        return User.builder()
                .avatarUri(oauth2User.getAttribute("avatar_url"))
                .email(oauth2User.getAttribute("email"))
                .authenticationType(AuthenticationType.GITHUB)
                .providerId(oauth2User.getName())
                .username(oauth2User.getName())
                .isEnabled(true)
                .build();
    }
}