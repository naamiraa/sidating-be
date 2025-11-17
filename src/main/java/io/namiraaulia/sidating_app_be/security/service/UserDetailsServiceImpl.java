package io.namiraaulia.sidating_app_be.security.service; 

import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import io.namiraaulia.sidating_app_be.restdto.external.UserProfileDTO;
import io.namiraaulia.sidating_app_be.restservice.ExternalApiService;
import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.List; 

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // @Autowired
    // private ExternalApiService externalApiService;

    // @Override
    // public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
    //     // Panggil BE-1 menggunakan endpoint search
    //     List<UserProfileDTO> userList = externalApiService.searchUserProfilesByName(username);

    //     // Cek jika BE-1 tidak menemukannya
    //     if (userList == null || userList.isEmpty()) {
    //         throw new UsernameNotFoundException("User " + username + " not found in BE-1 via search");
    //     }
        
    //     // Ambil user yang benar dari hasil search
    //     // (Harus difilter lagi, karena 'search' di BE-1 mencari 'name' bkn 'username')
    //     UserProfileDTO user = userList.stream()
    //                             .filter(u -> u.getUsername().equals(username))
    //                             .findFirst()
    //                             .orElse(null);
        
    //     if (user == null) {
    //          throw new UsernameNotFoundException("User " + username + " not found in search results");
    //     }

    //     Set<GrantedAuthority> authorities = new HashSet<>();
        
    //     // Ambil RoleName dari DTO
    //     String roleName = user.getRoleName(); 
        
    //     if (roleName == null) {
    //        roleName = "User"; 
    //     }
        
    //     authorities.add(new SimpleGrantedAuthority(roleName));

    //     //Return UserDetails
    //     return new User(
    //         user.getUsername(), 
    //         "",
    //         authorities
    //     );
    // }

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        UserProfile user = userProfileRepository.findByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        Set<GrantedAuthority> grantedAuthoritySet = new HashSet<>();
        String roleName = (user.getRole() != null) ? user.getRole().getRoleName() : "User";
        grantedAuthoritySet.add(new SimpleGrantedAuthority(roleName));

        return new User(user.getUsername(), user.getPassword(), grantedAuthoritySet);
    }


    // @Override
    // public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
    //     UserProfile user = userProfileRepository.findByUsername(username);

    //     Set<GrantedAuthority> grantedAuthoritySet = new HashSet<>();
    //     grantedAuthoritySet.add(new SimpleGrantedAuthority(user.getRole().getRoleName()));

    //     return new User(user.getUsername(), user.getPassword(), grantedAuthoritySet);
    // }
}