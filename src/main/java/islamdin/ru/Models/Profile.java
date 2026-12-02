package islamdin.ru.Models;

import jakarta.persistence.*;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne                          // один юзер ↔ один профиль
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String fullName;

    @Column(name = "first_name", length = 80)
    private String firstName;

    @Column(name = "last_name", length = 80)
    private String lastName;

    @Column(length = 30)
    private String phone;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getFirstName() {
        if (firstName != null) return firstName;
        if (fullName == null || fullName.isBlank()) return null;
        return fullName.trim().split("\\s+", 2)[0];
    }
    public void setFirstName(String firstName) { this.firstName = firstName; syncFullName(); }
    public String getLastName() {
        if (lastName != null) return lastName;
        if (fullName == null) return null;
        String[] parts = fullName.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : "";
    }
    public void setLastName(String lastName) { this.lastName = lastName; syncFullName(); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    private void syncFullName() {
        if (firstName != null || lastName != null)
            fullName = ((firstName == null ? "" : firstName.trim()) + " " + (lastName == null ? "" : lastName.trim())).trim();
    }

}
