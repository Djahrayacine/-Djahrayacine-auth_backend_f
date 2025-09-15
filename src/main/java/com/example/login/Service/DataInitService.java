package com.example.login.Service;

import com.example.login.Models.Group;
import com.example.login.Models.User;
import com.example.login.Repositories.GroupRepository;
import com.example.login.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.HashSet;

@Service
public class DataInitService implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (groupRepository.count() == 0) {
            // Create Groups with accessible pages
            Group adminGroup = new Group("ADMIN", "Administrator group");
            adminGroup.setAccessiblePages(new HashSet<>(Arrays.asList(
                    "CoresspondantExtern", "Coresspondantinterne", "ChequePage",
                    "CourrierArrive", "CourrierDepart", "CourrierSearch",
                    "ADMIN"
            )));

            Group userGroup = new Group("USER", "Regular user group");
            userGroup.setAccessiblePages(new HashSet<>(Arrays.asList(
                    "CourrierArrive", "CourrierDepart"
            )));

            Group managerGroup = new Group("MANAGER", "Manager group");
            managerGroup.setAccessiblePages(new HashSet<>(Arrays.asList(
                    "CoresspondantExtern", "ChequePage", "CourrierArrive"
            )));

            groupRepository.saveAll(Arrays.asList(adminGroup, userGroup, managerGroup));

            // Create Users
            User admin = new User("admin", passwordEncoder.encode("admin123"));
            admin.setGroups(new HashSet<>(Arrays.asList(adminGroup)));

            User user = new User("user", passwordEncoder.encode("user123"));
            user.setGroups(new HashSet<>(Arrays.asList(userGroup)));

            User manager = new User("manager", passwordEncoder.encode("manager123"));
            manager.setGroups(new HashSet<>(Arrays.asList(managerGroup)));

            userRepository.saveAll(Arrays.asList(admin, user, manager));

            System.out.println("Sample data initialized!");
            System.out.println("Users created:");
            System.out.println("- admin/admin123 (can access: admin_dashboard, user_profile, common_home)");
            System.out.println("- user/user123 (can access: user_profile, common_home)");
            System.out.println("- manager/manager123 (can access: manager_reports, user_profile, common_home)");
        }
    }
}