package com.apnabhopal.config;

import com.apnabhopal.entity.Area;
import com.apnabhopal.entity.AppUser;
import com.apnabhopal.entity.Category;
import com.apnabhopal.entity.City;
import com.apnabhopal.entity.Role;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.repository.AreaRepository;
import com.apnabhopal.repository.CategoryRepository;
import com.apnabhopal.repository.CityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CityRepository cityRepository;
    private final AreaRepository areaRepository;
    private final CategoryRepository categoryRepository;
    private final AppUserRepository userRepository;

    @Value("${app.admin.mobile:9999999999}")
    private String adminMobile;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Override
    @Transactional
    public void run(String... args) {
        if (cityRepository.count() == 0) {
            City bhopal = cityRepository.save(City.builder()
                    .name("Bhopal").slug("bhopal").state("Madhya Pradesh").build());
            List<String> areas = List.of("MP Nagar", "Arera Colony", "New Market", "Kolar Road",
                    "Hoshangabad Road", "Bairagarh", "Shahpura", "Indrapuri",
                    "Old Bhopal", "Govindpura", "Ayodhya Bypass", "Bittan Market");
            areaRepository.saveAll(areas.stream()
                    .map(n -> Area.builder().city(bhopal).name(n).build()).toList());
        }

        if (categoryRepository.count() == 0) {
            String[][] cats = {
                    {"Restaurants & Food", "restaurants", "🍴"},
                    {"Shopping", "shopping", "🛍️"},
                    {"Healthcare", "healthcare", "➕"},
                    {"Beauty & Salon", "beauty", "💄"},
                    {"Real Estate", "real-estate", "🏠"},
                    {"Automobile", "automobile", "🚗"},
                    {"Education", "education", "🎓"},
                    {"Home Services", "home-services", "🛠️"},
                    {"Professional Services", "professional", "💼"},
                    {"Finance & Insurance", "finance", "🏦"},
                    {"Digital & IT", "digital-it", "💻"}
            };
            for (String[] c : cats) {
                categoryRepository.save(Category.builder().name(c[0]).slug(c[1]).icon(c[2]).build());
            }
        }

        // app.admin.mobile mein ek ya kai numbers (comma se alag) likh sakte hain: har number ek admin
        // app.admin.email: one or more admin emails (comma separated) for free email OTP login
        for (String e : adminEmail.split(",")) {
            String email = e.trim().toLowerCase();
            if (email.isEmpty()) {
                continue;
            }
            AppUser existing = userRepository.findByEmailIgnoreCase(email).orElse(null);
            if (existing == null) {
                userRepository.save(AppUser.builder().name("Admin").email(email).role(Role.ADMIN).build());
            } else if (existing.getRole() != Role.ADMIN) {
                existing.setRole(Role.ADMIN);
                userRepository.save(existing);
            }
        }

        for (String m : adminMobile.split(",")) {
            String mobile = m.trim();
            if (mobile.isEmpty()) {
                continue;
            }
            AppUser existing = userRepository.findByMobile(mobile).orElse(null);
            if (existing == null) {
                userRepository.save(AppUser.builder().name("Admin").mobile(mobile).role(Role.ADMIN).build());
            } else if (existing.getRole() != Role.ADMIN) {
                existing.setRole(Role.ADMIN);
                userRepository.save(existing);
            }
        }
    }
}