package com.qshop.ecommerce.seed;

import com.qshop.ecommerce.account.Reward;
import com.qshop.ecommerce.entity.Product;
import com.qshop.ecommerce.entity.ProductBadge;
import com.qshop.ecommerce.payment.RazorpayClient;
import com.qshop.ecommerce.rbac.AppPermission;
import com.qshop.ecommerce.rbac.Permission;
import com.qshop.ecommerce.rbac.PermissionRepository;
import com.qshop.ecommerce.rbac.Role;
import com.qshop.ecommerce.rbac.RoleName;
import com.qshop.ecommerce.rbac.RoleRepository;
import com.qshop.ecommerce.repository.ProductRepository;
import com.qshop.ecommerce.user.UserAccount;
import com.qshop.ecommerce.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;

@Component
public class ShopSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ShopSeeder.class);

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final RazorpayClient razorpayClient;
    private final String uploadDir;

    public ShopSeeder(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder,
            RazorpayClient razorpayClient,
            @Value("${app.upload.dir}") String uploadDir) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.razorpayClient = razorpayClient;
        this.uploadDir = uploadDir;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        reconcileAccess();
        seedUser("anita", "anita@northline.shop", "Customer#12345", RoleName.CUSTOMER, 40, 10);
        seedUser("ravi", "ravi@northline.shop", "Staff#12345", RoleName.STAFF, 520, 30);
        seedUser("meera", "meera@northline.shop", "Admin#12345", RoleName.ADMIN, 1280, 80);
        if (productRepository.count() == 0) {
            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            for (CatalogItem item : CATALOG) {
                String fileName = item.slug() + ".svg";
                String accent = switch (item.badge()) {
                    case STANDARD -> "#6b7280";
                    case POPULAR -> "#1d4e89";
                    case FEATURED -> "#1f6b4a";
                    case LIMITED -> "#9a3412";
                };
                Files.writeString(directory.resolve(fileName), CoverArt.svg(item.category(), accent, item.category()));
                Product product = new Product();
                product.setName(item.name());
                product.setDescription(item.description());
                product.setPrice(item.price());
                product.setStockQuantity(item.stock());
                product.setCategory(item.category());
                product.setBrand(item.brand());
                product.setBadge(item.badge());
                product.setPointsEarned(item.pointsEarned());
                product.setImageUrl("/uploads/products/" + fileName);
                productRepository.save(product);
            }
            log.info("Seeded {} products into {}", CATALOG.size(), directory);
        }
        if (razorpayClient.enabled()) {
            log.info("Razorpay checkout is configured for key {}", razorpayClient.keyId());
        } else {
            log.warn("Razorpay keys are blank. Checkout stays closed until RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET are set.");
        }
    }

    private void reconcileAccess() {
        for (AppPermission permission : AppPermission.values()) {
            permissionRepository.findByName(permission.key())
                    .orElseGet(() -> permissionRepository.save(new Permission(permission.key())));
        }
        for (RoleName roleName : RoleName.values()) {
            Role role = roleRepository.findByName(roleName.name()).orElseGet(() -> new Role(roleName.name()));
            HashSet<Permission> grants = new HashSet<>();
            for (AppPermission permission : roleName.grants()) {
                grants.add(permissionRepository.findByName(permission.key()).orElseThrow());
            }
            role.getPermissions().clear();
            role.getPermissions().addAll(grants);
            roleRepository.save(role);
        }
    }

    private void seedUser(String username, String email, String password, RoleName roleName, int loyaltyPoints, int rewardPoints) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        Role role = roleRepository.findByName(roleName.name()).orElseThrow();
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setLoyaltyPoints(loyaltyPoints);
        user.setRewardPoints(rewardPoints);
        user.getCompletedRewards().add(Reward.WELCOME.name());
        user.getRoles().add(role);
        userRepository.save(user);
    }

    private record CatalogItem(
            String slug,
            String name,
            String description,
            String category,
            String brand,
            ProductBadge badge,
            BigDecimal price,
            int stock,
            int pointsEarned
    ) {
    }

    private static final List<CatalogItem> CATALOG = List.of(
            new CatalogItem("studio-headset", "Studio Headset",
                    "Closed-back headset with a flexible microphone and padded ear cups.",
                    "Audio", "Northline", ProductBadge.POPULAR, new BigDecimal("4999"), 14, 80),
            new CatalogItem("mechanical-keyboard", "Compact Mechanical Keyboard",
                    "Hot-swap switches, a gasket mount, and a full set of keycaps.",
                    "Keyboards", "Northline", ProductBadge.FEATURED, new BigDecimal("8499"), 9, 120),
            new CatalogItem("wireless-mouse", "Wireless Mouse",
                    "Lightweight wireless mouse with a high polling rate and cloth-friendly feet.",
                    "Mice", "Northline", ProductBadge.POPULAR, new BigDecimal("3299"), 20, 60),
            new CatalogItem("wireless-controller", "Wireless Controller",
                    "Hall-effect sticks and two rear buttons, with a rechargeable battery.",
                    "Controllers", "Harbor", ProductBadge.FEATURED, new BigDecimal("5499"), 11, 90),
            new CatalogItem("monitor-27", "27-inch Monitor",
                    "27-inch 240Hz display with a matte panel and a height-adjustable stand.",
                    "Displays", "Harbor", ProductBadge.LIMITED, new BigDecimal("24999"), 4, 260),
            new CatalogItem("capture-card", "4K Capture Card",
                    "4K pass-through capture card for a second computer or a console.",
                    "Streaming", "Fieldnote", ProductBadge.LIMITED, new BigDecimal("11999"), 6, 180),
            new CatalogItem("usb-microphone", "USB Microphone",
                    "Desktop USB microphone that sits beside the monitor.",
                    "Audio", "Fieldnote", ProductBadge.STANDARD, new BigDecimal("1499"), 30, 25),
            new CatalogItem("mouse-pad", "Cloth Mouse Pad",
                    "Extra-large cloth mouse pad with a stitched edge.",
                    "Mice", "Fieldnote", ProductBadge.STANDARD, new BigDecimal("1299"), 40, 20),
            new CatalogItem("keycap-set", "PBT Keycap Set",
                    "Doubleshot PBT keycaps in a standard Cherry profile.",
                    "Keyboards", "Northline", ProductBadge.STANDARD, new BigDecimal("999"), 35, 15),
            new CatalogItem("monitor-light", "Monitor Light Bar",
                    "Monitor light with separate warm and cool settings.",
                    "Desk", "Harbor", ProductBadge.POPULAR, new BigDecimal("2199"), 18, 40),
            new CatalogItem("console-dock", "Handheld Console Dock",
                    "Dock that outputs 1080p and charges the handheld from one adapter.",
                    "Handhelds", "Northline", ProductBadge.FEATURED, new BigDecimal("6999"), 8, 110),
            new CatalogItem("cable-kit", "Cable Management Kit",
                    "Short sleeved cables and clips for a tidy desk.",
                    "Desk", "Fieldnote", ProductBadge.STANDARD, new BigDecimal("499"), 50, 10)
    );
}
