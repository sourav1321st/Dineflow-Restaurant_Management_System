package com.dineflow_backend.restaurantmanagementsystem_bcknd.security;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import com.dineflow_backend.restaurantmanagementsystem_bcknd.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final RestaurantRepository restaurantRepository;

    @Override
    public UserDetails loadUserByUsername( String username)
            throws UsernameNotFoundException {

        Restaurant restaurant =
                restaurantRepository.findByEmail(username)
                        .orElseThrow(() ->
                                new UsernameNotFoundException("Restaurant not found"));

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(restaurant.getEmail())
                .password(restaurant.getPassword())
                .build();
    }
}
