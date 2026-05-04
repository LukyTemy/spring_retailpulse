package cz.mendelu.ea.domain.user;

import cz.mendelu.ea.domain.account.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "\"user\"")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    String name;

    @NotEmpty
    @Length(min = 3)
    String username;

    @NotNull
    @ManyToMany
    @EqualsAndHashCode.Exclude
    Set<Account> accounts = new HashSet<>();

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude
    Set<Account> ownedAccounts = new HashSet<>();

    public User(String name, String username) {
        this.name = name;
        this.username = username;
    }

    public void attachAccount(Account account) {
        this.accounts.add(account);
        account.getUsers().add(this);
    }

}
