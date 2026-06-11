package com.marketeye.backendserver.security;

import com.marketeye.backendserver.entity.User;
import com.marketeye.backendserver.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserPrincipalService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserPrincipal loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 유저입니다. id=" + id));
        return UserPrincipal.from(user);
    }
}
