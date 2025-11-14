package com.codewithmosh.store.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;


    // THÊM: Số điện thoại
    @Column(name = "phone_number") // Chỉ định tên cột trong DB là phone_number
    private String phoneNumber; // Tên biến trong Java: phoneNumber (camelCase)

    // THÊM: Địa chỉ mặc định
    @Column(name = "default_address") // Chỉ định tên cột trong DB là default_address
    private String defaultAddress; // Tên biến trong Java: defaultAddress (camelCase)


    // --- Cột Role Mới Được Thêm ---
    @Enumerated(EnumType.STRING) // Lưu trữ vai trò dưới dạng chuỗi (ví dụ: "CUSTOMER", "ADMIN")
    @Column(name = "role", nullable = false)
    @Builder.Default // Thiết lập giá trị mặc định khi sử dụng @Builder
    private Role role = Role.CUSTOMER; // Thiết lập giá trị mặc định là CUSTOMER

    @OneToMany(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();

    public void addAddress(Address address) {
        addresses.add(address);
        address.setUser(this);
    }

    public void removeAddress(Address address) {
        addresses.remove(address);
        address.setUser(null);
    }

    @OneToOne(mappedBy = "user", cascade = CascadeType.REMOVE)
    private Profile profile;

    @ManyToMany
    @JoinTable(
            name = "wishlist",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<Product> favoriteProducts = new HashSet<>();

    public void addFavoriteProduct(Product product) {
        favoriteProducts.add(product);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "password = " + password + ", " +
                "email = " + email + ", " +
                "role = " + role + ")"; // Đã thêm role vào toString
    }
}