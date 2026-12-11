package com.aikya.userservice.module.authentication.service;
import java.util.Locale;
import com.aikya.userservice.entity.User;
import com.aikya.userservice.entity.UserStatus;
import com.aikya.userservice.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DatabaseUserDetailsService implements UserDetailsService {
 private final UserRepository users;
 public DatabaseUserDetailsService(UserRepository users){this.users=users;}
 @Override @Transactional(readOnly=true)
 public UserDetails loadUserByUsername(String email)throws UsernameNotFoundException{
  User user=users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
  String[] authorities=user.getRoles().stream().map(role->"ROLE_"+role.getName().name()).toArray(String[]::new);
  return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
   .password(user.getPasswordHash()).authorities(authorities)
   .disabled(user.getStatus()==UserStatus.INACTIVE)
   .accountLocked(user.getStatus()==UserStatus.LOCKED).build();
 }
}
