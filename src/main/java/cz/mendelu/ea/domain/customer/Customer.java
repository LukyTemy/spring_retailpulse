package cz.mendelu.ea.domain.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Customer {

    @Id
    private String customerId;

    @NotNull
    private Integer age;

    @NotNull
    private String gender;

    public Customer(String customerId, Integer age, String gender) {
        this.customerId = customerId;
        this.age = age;
        this.gender = gender;
    }
}