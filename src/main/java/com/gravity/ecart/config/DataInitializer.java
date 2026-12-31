package com.gravity.ecart.config;

import com.gravity.ecart.entity.Category;
import com.gravity.ecart.entity.Product;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.repository.CategoryRepository;
import com.gravity.ecart.repository.ProductRepository;
import com.gravity.ecart.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("demo@ecart.in")) {
            User demo = new User();
            demo.setFullName("Aarav Sharma");
            demo.setEmail("demo@ecart.in");
            demo.setPhone("9876543210");
            demo.setPassword(passwordEncoder.encode("demo123"));
            demo.setRole("ROLE_USER");
            demo.setAddress("42 MG Road, Indiranagar");
            demo.setCity("Bengaluru");
            demo.setState("Karnataka");
            demo.setPincode("560038");
            userRepository.save(demo);
        }

        if (!userRepository.existsByEmailIgnoreCase("admin@ecart.in")) {
            User admin = new User();
            admin.setFullName("ECart Admin");
            admin.setEmail("admin@ecart.in");
            admin.setPhone("9000000001");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            admin.setAddress("ECart HQ, Cyber City");
            admin.setCity("Hyderabad");
            admin.setState("Telangana");
            admin.setPincode("500081");
            userRepository.save(admin);
        }
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0 && productRepository.count() > 0) {
            return;
        }

        Category shirts = getOrCreateCategory("Shirts", "shirts",
                "Crisp formal, casual, and linen shirts for everyday style.",
                "/images/products/shirt-oxford.jpg", 1);
        Category pants = getOrCreateCategory("Pants", "pants",
                "Stretch chinos, tapered denim jeans, and utility cargo trousers.",
                "/images/products/pant-chinos.jpg", 2);
        Category mobiles = getOrCreateCategory("Mobiles", "mobiles",
                "Latest 5G smartphones with AMOLED displays and pro cameras.",
                "/images/products/mobile-nova.jpg", 3);
        Category accessories = getOrCreateCategory("Mobile Accessories", "mobile-accessories",
                "ANC earbuds, GaN fast chargers, and high-capacity power banks.",
                "/images/products/acc-earbuds.svg", 4);
        Category laptops = getOrCreateCategory("Laptops", "laptops",
                "Thin ultrabooks, student laptops, and high-FPS gaming rigs.",
                "/images/products/laptop-pro.svg", 5);

        if (productRepository.count() > 0) {
            return;
        }

        List<Product> products = List.of(
                // --- SHIRTS ---
                buildProduct("EC-SH-101", "Classic Navy Slim-Fit Oxford Cotton Shirt", "Raymond Studio", shirts,
                        "1299.00", "2199.00", 38, 4.5, 1284, "/images/products/shirt-oxford.jpg",
                        "100% combed Oxford cotton, breathable everyday slim fit.",
                        "Crafted from 100% long-staple combed Oxford cotton|Tailored slim fit with curved hem and button-down collar|Pre-washed for extra softness and minimal shrinkage|Ideal for office meetings, smart casual outings, and weekend wear",
                        "Fabric:100% Oxford Cotton;Fit:Slim Fit;Collar:Button-Down;Sleeve:Full Sleeve;Care:Machine Wash Cold",
                        "Best Seller", true),

                buildProduct("EC-SH-102", "Red & Charcoal Plaid Flannel Casual Shirt", "Roadster Craft", shirts,
                        "999.00", "1799.00", 44, 4.4, 862, "/images/products/shirt-check.jpg",
                        "Soft brushed cotton flannel check shirt with dual chest pockets.",
                        "Ultra-soft double-brushed cotton flannel keeps you comfortable all day|Classic red and charcoal yarn-dyed check pattern|Adjustable buttoned cuffs and regular-tapered fit|Layers effortlessly over a solid tee or under a jacket",
                        "Fabric:Brushed Cotton Flannel;Fit:Regular Fit;Pattern:Check / Plaid;Sleeve:Full Sleeve;Occasion:Casual",
                        "Limited Time Deal", true),

                buildProduct("EC-SH-103", "Crisp White Linen Mandarin-Collar Shirt", "LinenClub", shirts,
                        "1599.00", "2499.00", 29, 4.6, 540, "/images/products/shirt-linen.svg",
                        "Airy European-flax linen shirt with modern band collar.",
                        "Woven from breathable cotton-linen blend for warm Indian summers|Minimalist mandarin collar for refined casual styling|Natural moisture-wicking finish with pearl-tone buttons|Perfect for resort travel, festive lunches, and evening dinners",
                        "Fabric:55% Linen, 45% Cotton;Fit:Tailored Fit;Collar:Mandarin / Band;Sleeve:Full Sleeve;Color:Optic White",
                        "ECart Choice", false),

                // --- PANTS ---
                buildProduct("EC-PT-201", "Khaki Beige Stretch Slim-Fit Cotton Chinos", "Allen Solly", pants,
                        "1499.00", "2599.00", 41, 4.5, 1109, "/images/products/pant-chinos.jpg",
                        "2-way stretch cotton twill chinos with clean flat front.",
                        "Premium 98% cotton + 2% elastane twill for unrestricted movement|Fade-resistant khaki dye retains color wash after wash|Reinforced slant side pockets and buttoned welt back pockets|Pairs sharply with Oxford shirts, polos, and sneakers",
                        "Fabric:98% Cotton, 2% Elastane;Fit:Slim Fit;Rise:Mid Rise;Closure:Zip & Button;Color:Khaki Beige",
                        "Best Seller", true),

                buildProduct("EC-PT-202", "Dark Indigo Tapered Stretch Denim Jeans", "Levi's Vibe", pants,
                        "1999.00", "3299.00", 35, 4.7, 2340, "/images/products/pant-jeans.jpg",
                        "Classic 5-pocket dark wash denim with subtle contrast stitching.",
                        "Durable mid-weight stretch denim engineered for all-day comfort|Modern tapered leg with room at the thigh and clean ankle finish|Authentic antique-brass rivets and contrast tan topstitching|Versatile deep indigo wash works from day to night",
                        "Fabric:Cotton Stretch Denim;Fit:Tapered Slim;Wash:Dark Indigo;Pockets:5 Pockets;Care:Wash Inside Out",
                        "ECart Choice", true),

                buildProduct("EC-PT-203", "Olive Green Tapered Utility Cargo Trousers", "Highlander Pro", pants,
                        "1349.00", "2299.00", 26, 4.3, 618, "/images/products/pant-cargo.svg",
                        "6-pocket cotton ripstop cargo pants with tapered cuff.",
                        "Rugged cotton-twill weave built for travel and everyday utility|Six functional pockets including dual gusseted thigh cargo flaps|Elasticated comfort waistband tab with belt loops|Relaxed upper fit tapering cleanly toward the hem",
                        "Fabric:Cotton Ripstop Twill;Fit:Tapered Cargo;Pockets:6 Utility Pockets;Rise:Mid Rise;Color:Olive Green",
                        "New Arrival", false),

                // --- MOBILES ---
                buildProduct("EC-MB-301", "Nova X5 Pro 5G (8GB RAM, 256GB, Glacier Blue)", "NovaTech", mobiles,
                        "24999.00", "31999.00", 22, 4.6, 3812, "/images/products/mobile-nova.jpg",
                        "6.7\" 120Hz AMOLED, 64MP OIS triple camera, 5000mAh 80W fast charge.",
                        "Stunning 6.7-inch FHD+ 120Hz AMOLED display with HDR10+ brightness|64MP Sony OIS triple camera system with 4K 60fps video|Flagship 4nm 5G octa-core processor for smooth multitasking|5000mAh battery powers up to 60% in just 18 minutes via 80W flash charge",
                        "Display:6.7\" 120Hz AMOLED;RAM / Storage:8GB / 256GB;Camera:64MP OIS + 8MP + 2MP;Battery:5000mAh (80W);OS:Android 16",
                        "Best Seller", true),

                buildProduct("EC-MB-302", "Edge Forge 5G Gaming (12GB RAM, 256GB, Obsidian)", "ApexMobile", mobiles,
                        "32999.00", "41999.00", 16, 4.7, 1945, "/images/products/mobile-edge.jpg",
                        "Vapor-chamber cooled 5G powerhouse with 144Hz LTPO screen & shoulder triggers.",
                        "Blazing 144Hz AMOLED screen with 480Hz touch sampling for competitive gaming|Multi-layer vapor chamber cooling keeps frame rates locked under heavy load|12GB LPDDR5X RAM + UFS 4.0 storage for instant app and game loads|Dual stereo speakers with Dolby Atmos and 5500mAh marathon battery",
                        "Display:6.78\" 144Hz AMOLED;RAM / Storage:12GB / 256GB;Processor:Flagship 5G Gaming SoC;Battery:5500mAh (100W);Color:Matte Obsidian",
                        "Limited Time Deal", true),

                buildProduct("EC-MB-303", "Titan Ultra 5G (12GB RAM, 512GB, Natural Titanium)", "AeroOne", mobiles,
                        "58999.00", "69999.00", 11, 4.8, 2765, "/images/products/mobile-titan.svg",
                        "Aerospace titanium frame, pro triple 50MP telephoto camera & IP68 rating.",
                        "Precision-milled aerospace titanium frame with ceramic shield glass|Pro triple 50MP camera system with 5x optical periscope zoom|Intelligent on-device AI photography and real-time voice translation|IP68 dust/water resistance with wireless magnetic fast charging",
                        "Frame:Natural Titanium;Display:6.8\" LTPO 120Hz;RAM / Storage:12GB / 512GB;Waterproof:IP68 Rated;Camera:Triple 50MP Pro",
                        "ECart Choice", true),

                // --- MOBILE ACCESSORIES ---
                buildProduct("EC-AC-401", "SonicPods Pro ANC True Wireless Earbuds", "SoundArc", accessories,
                        "2999.00", "5999.00", 58, 4.5, 4210, "/images/products/acc-earbuds.svg",
                        "42dB active noise cancellation, 38-hour battery, Bluetooth 5.4.",
                        "Hybrid 42dB active noise cancellation blocks commute and office chatter|11mm bio-composite drivers deliver punchy bass and clear vocals|Up to 38 hours total playback with USB-C fast-charging pocket case|Quad-mic AI ENC for crystal-clear voice calls and IPX5 sweat resistance",
                        "ANC:Up to 42dB Hybrid;Playback:38 Hours Total;Connectivity:Bluetooth 5.4;Waterproof:IPX5 Rated;Color:Pearl White",
                        "Best Seller", true),

                buildProduct("EC-AC-402", "VoltCore 20000mAh 45W PD Fast Power Bank", "ChargeGrid", accessories,
                        "1899.00", "3499.00", 47, 4.4, 1690, "/images/products/acc-powerbank.svg",
                        "Anodized slim aluminum body, dual USB-C PD, airline-safe capacity.",
                        "Charges smartphones up to 4 times and tops up USB-C tablets & laptops|45W Power Delivery fast output with simultaneous 3-device charging|Precision matte-black aluminum shell with subtle LED battery readout|Built-in 12-layer surge, thermal, and short-circuit safety protection",
                        "Capacity:20000mAh (74Wh);Max Output:45W USB-C PD;Ports:2× USB-C, 1× USB-A;Body:Anodized Aluminum;Airline Safe:Yes",
                        "Limited Time Deal", true),

                buildProduct("EC-AC-403", "HyperGaN 65W Dual USB-C Charger + Braided Cable", "ChargeGrid", accessories,
                        "1499.00", "2499.00", 63, 4.6, 2088, "/images/products/acc-charger.svg",
                        "Compact GaN II wall adapter with 1.8m 100W nylon-braided USB-C cable.",
                        "Next-gen GaN II tech shrinks a 65W laptop brick into a pocket cube|Dual USB-C + USB-A ports smartly split power across phone and laptop|Includes tangle-free 1.8m reinforced braided nylon USB-C cable|Foldable universal-safe prongs ideal for college, office, and travel",
                        "Power:65W GaN II;Ports:2× USB-C + 1× USB-A;Cable Included:1.8m Braided USB-C;Compatibility:Laptops & Phones;Protection:Thermal Guard",
                        "ECart Choice", false),

                // --- LAPTOPS ---
                buildProduct("EC-LP-501", "ZenBook Pro 14 OLED (i7 / 16GB / 1TB SSD, Silver)", "VertexBook", laptops,
                        "74999.00", "92999.00", 14, 4.7, 986, "/images/products/laptop-pro.svg",
                        "14\" 2.8K OLED ultrabook, machined aluminum body, 14-hour battery.",
                        "Vibrant 14-inch 2.8K OLED display with 100% DCI-P3 color accuracy|Intel Core Ultra 7 processor with 16GB LPDDR5X RAM & 1TB PCIe 4.0 SSD|Featherweight 1.28 kg machined silver aluminum unibody design|Backlit keyboard, Thunderbolt 4 ports, Wi-Fi 6E & rapid USB-C charging",
                        "Processor:Core Ultra 7;Display:14\" 2.8K OLED;RAM / Storage:16GB / 1TB SSD;Weight:1.28 kg;Battery:Up to 14 hrs",
                        "ECart Choice", true),

                buildProduct("EC-LP-502", "Viper G15 Gaming Laptop (Ryzen 7 / 16GB / RTX 4060)", "ApexRig", laptops,
                        "84999.00", "109999.00", 9, 4.6, 742, "/images/products/laptop-gaming.svg",
                        "15.6\" 165Hz FHD display, RTX 4060 8GB graphics, amber backlit keys.",
                        "Dedicated RTX 4060 8GB GDDR6 GPU powers AAA games & 3D rendering|15.6-inch 165Hz IPS display delivers tear-free competitive visuals|Dual-fan cryo exhaust vents with wide copper heat pipes|Warm amber 4-zone backlit keyboard, upgradeable RAM & dual M.2 SSD slots",
                        "Processor:Ryzen 7 Octa-Core;GPU:RTX 4060 8GB;Display:15.6\" 165Hz IPS;RAM / Storage:16GB / 512GB SSD;Keyboard:Amber Backlit",
                        "Limited Time Deal", true),

                buildProduct("EC-LP-503", "CloudAir 13.6 Everyday Laptop (16GB / 512GB, Space Gray)", "VertexBook", laptops,
                        "52999.00", "64999.00", 19, 4.5, 1435, "/images/products/laptop-air.svg",
                        "Silent fanless slim laptop built for coding, study, and travel.",
                        "Whisper-quiet thin chassis slips effortlessly into any backpack|Crisp 13.6-inch anti-glare IPS screen ideal for long coding & reading|All-day 15-hour battery life with 1080p privacy webcam & fingerprint login|Pre-loaded productivity suite with 2-year onsite warranty support",
                        "Display:13.6\" FHD+ IPS;RAM / Storage:16GB / 512GB SSD;Weight:1.19 kg;Battery:Up to 15 hrs;Color:Space Gray",
                        "Best Seller", false)
        );

        productRepository.saveAll(products);
    }

    private Category getOrCreateCategory(String name, String slug, String description, String imageUrl, int order) {
        return categoryRepository.findBySlugIgnoreCase(slug)
                .orElseGet(() -> categoryRepository.save(new Category(name, slug, description, imageUrl, order)));
    }

    private Product buildProduct(String sku, String name, String brand, Category category,
                                 String price, String mrp, int stock, double rating, int reviews,
                                 String imageUrl, String shortDesc, String desc, String specs,
                                 String badge, boolean featured) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setBrand(brand);
        p.setCategory(category);
        p.setPrice(new BigDecimal(price));
        p.setMrp(new BigDecimal(mrp));
        p.setStockQuantity(stock);
        p.setRating(rating);
        p.setReviewCount(reviews);
        p.setImageUrl(imageUrl);
        p.setShortDescription(shortDesc);
        p.setDescription(desc);
        p.setSpecs(specs);
        p.setBadge(badge);
        p.setFeatured(featured);
        return p;
    }
}
