package Loyalty.account;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    private final CustomerAccountRepository accounts;

    public CustomerUserDetailsService(CustomerAccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        CustomerAccount a = accounts.findByPhone(phone)
                .orElseThrow(() -> new UsernameNotFoundException("No account"));
        return User.withUsername(a.getPhone())
                .password(a.getPasswordHash())
                .roles("CUSTOMER")
                .build();
    }
}