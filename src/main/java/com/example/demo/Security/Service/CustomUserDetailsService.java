package com.example.demo.Security.Service;

import com.example.demo.Bean.User;
import com.example.demo.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        
        // 创建一个基本的ROLE_USER角色，如果需要更复杂的角色管理，可以扩展此部分
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(), // 这里应该已经是加密的密码
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
