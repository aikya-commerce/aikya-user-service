package com.aikya.userservice.module.registration.service;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import com.aikya.userservice.config.SnowflakeIdGenerator;
import com.aikya.userservice.entity.Role;
import com.aikya.userservice.entity.RoleName;
import com.aikya.userservice.entity.User;
import com.aikya.userservice.exception.DuplicateResourceException;
import com.aikya.userservice.exception.InvalidRequestException;
import com.aikya.userservice.module.registration.dto.RegisterRequest;
import com.aikya.userservice.module.registration.dto.RegisterResponse;
import com.aikya.userservice.repository.RoleRepository;
import com.aikya.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class RegistrationService {
 private static final Logger log=LoggerFactory.getLogger(RegistrationService.class);
 private final UserRepository users; private final RoleRepository roles;
 private final PasswordEncoder encoder; private final SnowflakeIdGenerator ids;
 public RegistrationService(UserRepository users,RoleRepository roles,PasswordEncoder encoder,SnowflakeIdGenerator ids){
  this.users=users;this.roles=roles;this.encoder=encoder;this.ids=ids;
 }
 @Transactional
 public RegisterResponse register(RegisterRequest request){
  String email=request.email().trim().toLowerCase(Locale.ROOT);
  if(request.password().getBytes(StandardCharsets.UTF_8).length>72)
   throw new InvalidRequestException("Password must not exceed 72 UTF-8 bytes");
  if(users.existsByEmail(email)) throw new DuplicateResourceException("An account with this email already exists");
  Role customer=roles.findByName(RoleName.CUSTOMER).orElseThrow(()->new IllegalStateException("Required CUSTOMER role is missing; verify Flyway role seed data"));
  User user=new User(email,encoder.encode(request.password()));
  user.setId(ids.nextId()); user.addRole(customer);
  try{
   User saved=users.saveAndFlush(user);
   Set<String> assigned=saved.getRoles().stream().map(r->r.getName().name()).collect(Collectors.toUnmodifiableSet());
   log.info("Registration completed userId={} roleCount={}",saved.getId(),assigned.size());
   return new RegisterResponse(saved.getId(),saved.getEmail(),saved.getStatus().name(),assigned);
  }catch(DataIntegrityViolationException ex){
   log.warn("Registration rejected by database uniqueness constraint");
   throw new DuplicateResourceException("An account with this email already exists");
  }
 }
}
