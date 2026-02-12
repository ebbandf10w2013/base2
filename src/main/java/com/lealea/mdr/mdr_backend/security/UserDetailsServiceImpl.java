package com.lealea.mdr.mdr_backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.lealea.mdr.mdr_backend.user.model.UserModel;
import com.lealea.mdr.mdr_backend.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService{

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetailsImpl loadUserByUsername(String id) throws UsernameNotFoundException {

        try {
            UserModel userModel = userRepository.findById(id).get();
            return UserDetailsImpl.build(userModel);
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
            return null;   
        }   
    }
}
