package com.dayafabricflow.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    @Column(name = "role_code", nullable = false, unique = true)
    private String code;

    @Column(name = "role_name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class Role {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
