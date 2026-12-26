package br.csi.trilhodostolosficha.security;

import br.csi.trilhodostolosficha.model.User;
import br.csi.trilhodostolosficha.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ResourceAuthorizationService {

    private final UserRepository userRepository;

    public ResourceAuthorizationService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    public boolean isCurrentUser(Long userId) {
        return currentUserId().filter(userId::equals).isPresent();
    }

    private Optional<Long> currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(authentication.getName()).map(User::getId);
    }
}
