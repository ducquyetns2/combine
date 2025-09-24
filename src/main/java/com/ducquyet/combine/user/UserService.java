package com.ducquyet.combine.user;

import com.ducquyet.combine.dao.UserSearchDao;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "users")
public class UserService {
    private final UserRepository userRepository;
    private final RedisTemplate<String,Object> redisTemplate;
    private final UserMapper userMapper;
    private final UserSearchDao userSearchDao;
    @Cacheable
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    public User getUserById(Integer userId) {
        redisTemplate.opsForHash().put("users",userId.toString(),userRepository.findById(userId).orElseThrow());
        return userRepository.findById(userId).orElseThrow();
    }
    @Cacheable(key="#username")
    public UserRedis getUserRedisByUsername(String username) {
        User user=userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " not found"));
        return userMapper.toUserRedis(user);
    }
    public User  getUserByUsernameUsingCriteria(String username) {
        return userSearchDao.searchByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException(username+" not found")
        );
    }
}
