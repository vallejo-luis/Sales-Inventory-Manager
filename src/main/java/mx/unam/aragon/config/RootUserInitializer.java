// package mx.unam.aragon.config;
//
// import mx.unam.aragon.entity.RoleEntity;
// import mx.unam.aragon.entity.UserEntity;
// import mx.unam.aragon.repository.RoleRepository;
// import mx.unam.aragon.repository.UserRepository;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
//
// import java.util.HashSet;
// import java.util.Set;
//
// @Component
// public class RootUserInitializer implements CommandLineRunner {
//
//     @Autowired
//     private UserRepository userRepository;
//
//     @Autowired
//     private RoleRepository roleRepository;
//
//     @Autowired
//     private PasswordEncoder passwordEncoder;
//
//     @Override
//     public void run(String... args) throws Exception {
//         if (userRepository.findByUsername("root").isEmpty()) {
//             UserEntity rootUser = new UserEntity();
//             rootUser.setUsername("root");
//             rootUser.setPassword(passwordEncoder.encode("123"));
//             rootUser.setEmail("root@email.com");
//             rootUser.setName("Usuario Root");
//             rootUser.setEnabled(true);
//
//             RoleEntity adminRole = roleRepository.findByName("ROLE_ADMIN");
//             if (adminRole != null) {
//                 adminRole = new RoleEntity();
//                 adminRole.setName("ROLE_ADMIN");
//                 roleRepository.save(adminRole);
//             }
//
//             Set<RoleEntity> roles = new HashSet<>();
//             roles.add(adminRole);
//             rootUser.setRoles(roles);
//
//             userRepository.save(rootUser);
//             System.out.println("Usuario Root creado exitosamente");
//         } else {
//             System.out.println("El usuario Root ya existe");
//         }
//     }
// }
//