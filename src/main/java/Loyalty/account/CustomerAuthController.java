package Loyalty.account;

import Loyalty.customer.Customer;
import Loyalty.customer.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequestMapping("/customer")
public class CustomerAuthController {

    private final CustomerAccountRepository accounts;
    private final CustomerRepository customers;
    private final PasswordEncoder encoder;

    public CustomerAuthController(CustomerAccountRepository accounts,
                                  CustomerRepository customers,
                                  PasswordEncoder encoder) {
        this.accounts = accounts;
        this.customers = customers;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "customer-login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "customer-register";
    }

    @PostMapping("/register")
    @Transactional
    public String register(@RequestParam String name,
                           @RequestParam String phone,
                           @RequestParam String password,
                           Model model) {
        String p = phone.replaceAll("\\D", "");
        String n = name.trim();

        if (n.isEmpty() || p.length() != 10 || password.length() < 6) {
            model.addAttribute("error",
                    "Enter your name, a 10-digit mobile number and a password of 6+ characters.");
            return "customer-register";
        }
        if (accounts.existsByPhone(p)) {
            model.addAttribute("error",
                    "This mobile number is already registered. Please log in.");
            return "customer-register";
        }

        Customer customer = customers.findByMobile(p)
                .orElseGet(() -> customers.save(new Customer(n, p)));

        CustomerAccount acc = new CustomerAccount();
        acc.setPhone(p);
        acc.setPasswordHash(encoder.encode(password));
        acc.setCustomerId(customer.getId());
        accounts.save(acc);

        return "redirect:/customer/login?registered";
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        CustomerAccount acc = accounts.findByPhone(principal.getName()).orElseThrow();
        Customer c = customers.findById(acc.getCustomerId()).orElseThrow();
        if (acc.isMustChangePassword()) return "redirect:/customer/password";
        model.addAttribute("firstName", c.getName());
        model.addAttribute("cardUrl", "/c/" + c.getPublicId());
        return "customer-dashboard";
    }
}