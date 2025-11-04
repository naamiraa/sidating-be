package io.namiraaulia.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.RoleRepository;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.namiraaulia.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.namiraaulia.sidating_app_be.security.jwt.JwtUtils;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;

@Service
public class UserProfileRestServiceImpl implements UserProfileRestService {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;



    // 2. Tambahkan method @PostConstruct ini
    @PostConstruct
    public void initializeDefaultUsers() {
        System.out.println("Checking and initializing default roles and users...");

        // --- BUAT ROLES ---
        // Cek dan buat role "Admin"
        // 'if' TIDAK BOLEH nested, harus sejajar
        Role adminRole = roleRepository.findByRoleName("Admin").orElse(null);
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setRoleName("Admin");
            roleRepository.save(adminRole);
            System.out.println("Created 'Admin' role.");
        }

        // Cek dan buat role "User"
        Role userRole = roleRepository.findByRoleName("User").orElse(null);
        if (userRole == null) {
            userRole = new Role();
            userRole.setRoleName("User");
            roleRepository.save(userRole);
            System.out.println("Created 'User' role.");
        }

        // --- BUAT USERS ---
        // Cek dan buat user "admin"
        if (userProfileRepository.findByUsername("admin") == null) {
            UserProfile adminUser = new UserProfile();
            adminUser.setName("Admin");
            adminUser.setUsername("admin");
            adminUser.setNickname("Admin");
            adminUser.setEmail("admin@sidating.app");
            adminUser.setPhoneNumber("0000000000");
            // Gunakan PasswordEncoder yang sudah di-autowired
            adminUser.setPassword(hashPassword("admin123"));
            adminUser.setRole(adminRole); // Gunakan variabel 'adminRole'
            adminUser.setActive(true);
            userProfileRepository.save(adminUser);
            System.out.println("Created 'admin' user.");
        }

        // Cek dan buat user "user"
        if (userProfileRepository.findByUsername("user")==null) {
            UserProfile defaultUser = new UserProfile();
            defaultUser.setName("User");
            defaultUser.setUsername("user");
            defaultUser.setNickname("User");
            defaultUser.setEmail("user@sidating.app");
            defaultUser.setPhoneNumber("0000000002");
            defaultUser.setPassword(hashPassword("user123"));
            defaultUser.setRole(userRole); // Gunakan variabel 'userRole'
            defaultUser.setActive(true);
            userProfileRepository.save(defaultUser);
            System.out.println("Created 'user' user.");
        }
        
        System.out.println("Default user initialization complete.");
    }



    @Override
    public UserProfileResponseDTO createUserProfile(AddUserProfileRequestDTO dto) {

        // Cek duplikasi username
        if (userProfileRepository.findByUsername(dto.getUsername()) != null) {
            throw new RuntimeException("Username sudah digunakan. Silakan pilih username lain.");
        }

        // Cari Role berdasarkan nama
        Role role = roleRepository.findByRoleName(dto.getRoleName())
            .orElseThrow(() -> new EntityNotFoundException("Role not found with name: " + dto.getRoleName()));

        // validasi password wajib diisi saat create user
        if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
            throw new RuntimeException("Password is required untuk membuat akun baru.");
        }

        // Buat object UserProfile
        UserProfile userProfile = UserProfile.builder()
            .username(dto.getUsername())
            .password(hashPassword(dto.getPassword())) 
            .role(role)
            .name(dto.getName())
            .nickname(dto.getNickname())
            .birthdate(dto.getBirthdate())
            .hobbies(convertListToString(dto.getHobbies()))
            .gender(dto.getGender())
            .location(dto.getLocation())
            .bio(dto.getBio())
            .email(dto.getEmail())
            .phoneNumber(dto.getPhoneNumber())
            .interests(convertListToString(dto.getInterests()))
            .isActive(dto.isActive())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    }



    @Override
    public String hashPassword(String password) {
        return this.passwordEncoder.encode(password); 
    }
    

    @Override
    public List<UserProfileResponseDTO> getAllUserProfile() {
        // List<UserProfile> allUserProfiles = userProfileRepository.findAll();


        // return allUserProfiles.stream()
        //     .filter(profile -> profile.getDeletedAt() == null)
        //     .map(this::convertToUserProfileResponseDTO)
        //     .collect(Collectors.toList());

        UserProfile authUser = getAuthenticatedUser();
        if(!isAdmin(authUser)){
            throw new SecurityException("You are not authorizez to view all user profiles.");
        }

        return userProfileRepository.findAll()
            .stream()
            .map(this::convertToUserProfileResponseDTO)
            .collect(Collectors.toList());
    }



    @Override
    public List<UserProfileResponseDTO> searchUserProfilesByName(String name) {
        List<UserProfile> userProfiles;

        // If search term is empty or null, return all profiles
        if (name == null || name.trim().isEmpty()) {
            userProfiles = userProfileRepository.findAll();
        } else {
            // Search by name containing (case-insensitive)
            userProfiles = userProfileRepository.findByNameContainingIgnoreCase(name.trim());
        }

        // Convert to DTOs
        return userProfiles.stream()
                .map(this::convertToUserProfileResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserProfileResponseDTO getUserProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findById(id).orElse(null);
        if (userProfile == null) {
            return null;
        }

        UserProfile authUser = getAuthenticatedUser();
        boolean isOwner = authUser.getId().equals(id);

        if(!isOwner && !isAdmin(authUser)){
            throw new SecurityException("You are not authorized to view this specific profile.");
        }
        
        return convertToUserProfileResponseDTO(userProfile);
    }

    // @Override
    // public UserProfileResponseDTO updateUserProfile(UpdateUserProfileRequestDTO dto) {
    //     UserProfile userProfile = userProfileRepository.findById(dto.getId()).orElse(null);

    //     if (userProfile == null) return null;


    //     UserProfile authUser = getAuthenticatedUser();
    //     boolean isOwner = authUser.getId().equals(userProfile.getId());
    //     if(!isOwner && !isAdmin(authUser)){
    //         throw new SecurityException("You are not authorized to view this specific profile.");
    //     }

    //     // CEK DUPLIKAT USERNAME
    //     UserProfile existingUser = userProfileRepository.findByUsername(dto.getUsername());
    //     if (existingUser != null && !existingUser.getId().equals(userProfile.getId())) {
    //         throw new RuntimeException("Username sudah digunakan oleh user lain!");
    //     }

    //     Role role = roleRepository.findByRoleName(dto.getRoleName())
    //         .orElseThrow(() -> new RuntimeException("Role not found with name " + dto.getRoleName()));
        
    //     userProfile = userProfile.toBuilder()
    //             .username(dto.getUsername()) // Ditambahkan dari DTO
    //             .password(hashPassword(dto.getPassword()))
    //             .role(role)
    //             .name(dto.getName())
    //             .nickname(dto.getNickname())
    //             .birthdate(dto.getBirthdate())
    //             .hobbies(convertListToString(dto.getHobbies()))
    //             .gender(dto.getGender())
    //             .location(dto.getLocation())
    //             .bio(dto.getBio())
    //             .email(dto.getEmail())
    //             .phoneNumber(dto.getPhoneNumber())
    //             .interests(convertListToString(dto.getInterests()))
    //             .isActive(dto.isActive())
    //             .updatedAt(LocalDateTime.now())
    //             .build();

    //     return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    // }



    @Override
    public UserProfileResponseDTO updateUserProfile(UpdateUserProfileRequestDTO dto) {
        UserProfile userProfile = userProfileRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("User profile not found with id: " + dto.getId()));

        //hanya pemilik atau admin yang boleh update
        UserProfile authUser = getAuthenticatedUser();
        boolean isOwner = authUser.getId().equals(userProfile.getId());
        System.out.println("Auth ID: " + authUser.getId());
        System.out.println("Profile ID: " + userProfile.getId());
        System.out.println("Is Admin: " + isAdmin(authUser));

        if (!isOwner && !isAdmin(authUser)) {
            throw new SecurityException("You are not authorized to update this profile.");
        }

        // Cek duplikasi username (kecuali dirinya sendiri)
        UserProfile existingUser = userProfileRepository.findByUsername(dto.getUsername());
        if (existingUser != null && !existingUser.getId().equals(userProfile.getId())) {
            throw new RuntimeException("Username sudah digunakan oleh user lain!");
        }

        Role role = roleRepository.findByRoleName(dto.getRoleName())
                .orElseThrow(() -> new RuntimeException("Role not found with name " + dto.getRoleName()));

        UserProfile.UserProfileBuilder builder = userProfile.toBuilder()
                .username(dto.getUsername())
                .role(role)
                .name(dto.getName())
                .nickname(dto.getNickname())
                .birthdate(dto.getBirthdate())
                .hobbies(convertListToString(dto.getHobbies()))
                .gender(dto.getGender())
                .location(dto.getLocation())
                .bio(dto.getBio())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .interests(convertListToString(dto.getInterests()))
                .isActive(dto.isActive())
                .updatedAt(LocalDateTime.now());

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            builder.password(hashPassword(dto.getPassword()));
        }

        userProfile = builder.build();
        userProfileRepository.save(userProfile);

        return convertToUserProfileResponseDTO(userProfile);
    }

    @Override
    public UserProfileResponseDTO deleteUserProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findById(id).orElse(null);
        if (userProfile == null) {
            return null;
        }
        UserProfile authUser = getAuthenticatedUser();
        if (!isAdmin(authUser)){
            throw new SecurityException("You are not authorized to delete profiles.");
        }

        // Soft delete
        userProfile.setDeletedAt(LocalDateTime.now());
        return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    }

    private String convertListToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(", ", list);
    }

    private UserProfileResponseDTO convertToUserProfileResponseDTO(UserProfile userProfile) {

        Integer age = null;
        String ageGroup = null;

        if (userProfile.getBirthdate() != null) {
            age = Period.between(userProfile.getBirthdate(), LocalDate.now()).getYears();

            if (age >= 18 && age <= 25) {
                ageGroup = "18-25";
            } else if (age >= 26 && age <= 35) {
                ageGroup = "26-35";
            } else if (age >= 36 && age <= 45) {
                ageGroup = "36-45";
            } else if (age > 45) {
                ageGroup = "45+";
            } else {
                ageGroup = "Under 18";
            }
        }

        return UserProfileResponseDTO.builder()
                .id(userProfile.getId())

                .username(userProfile.getUsername())
                .roleName(userProfile.getRole() != null ? userProfile.getRole().getRoleName() : null)


                .name(userProfile.getName())
                .nickname(userProfile.getNickname())
                .birthdate(userProfile.getBirthdate())
                .age(age)
                .ageGroup(ageGroup)
                .hobbies(userProfile.getHobbies())
                .gender(userProfile.getGender())
                .location(userProfile.getLocation())
                .bio(userProfile.getBio())
                .email(userProfile.getEmail())
                .phoneNumber(userProfile.getPhoneNumber())
                .interests(userProfile.getInterests())
                .createdAt(userProfile.getCreatedAt())
                .updatedAt(userProfile.getUpdatedAt())
                .isActive(userProfile.isActive())
                .build();
    }




    //p07
    private UserProfile getAuthenticatedUser() {
        // 1. Mengambil username dari token JWT
        String currentUsername = jwtUtils.getCurrentUsername();
        UserProfile authUser = userProfileRepository.findByUsername(currentUsername);
        if(authUser == null) {
            throw new UsernameNotFoundException("Authenticated user not found.");
        }
        
        // 3. Kembalikan user yang ditemukan
        return authUser;
    }


    private boolean isAdmin(UserProfile user) {
        return user.getRole() != null && "Admin".equalsIgnoreCase(user.getRole().getRoleName());
    }
}