package cz.mendelu.ea.domain.customer;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerRequest {

    @NotNull private Integer age;
    @NotNull private String gender;

    public void toCustomer(Customer customer) {
        customer.setAge(age);
        customer.setGender(gender);
    }
}