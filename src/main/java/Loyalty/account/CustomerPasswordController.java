package Loyalty.account;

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
public class CustomerPasswordController {

    private final CustomerAccountRepository accounts;
    private final PasswordEncoder encoder;

    public CustomerPasswordController(CustomerAccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @GetMapping("/password")
    public String page(Principal principal, Model model) {
        CustomerAccount acc = accounts.findByPhone(principal.getName()).orElseThrow();
        model.addAttribute("forced", acc.isMustChangePassword());
        return "customer-password";
    }

    @PostMapping("/password")
    @Transactional
    public String change(Principal principal,
                         @RequestParam String current,
                         @RequestParam String newPassword,
                         @RequestParam String confirm,
                         Model model) {
        CustomerAccount acc = accounts.findByPhone(principal.getName()).orElseThrow();
        model.addAttribute("forced", acc.isMustChangePassword());

        if (!encoder.matches(current, acc.getPasswordHash())) {
            model.addAttribute("error", "Your current password is wrong.");
            return "customer-password";
        }
        if (newPassword.length() < 6) {
            model.addAttribute("error", "The new password must be at least 6 characters.");
            return "customer-password";
        }
        if (!newPassword.equals(confirm)) {
            model.addAttribute("error", "The two new passwords do not match.");
            return "customer-password";
        }
        if (newPassword.equals(current)) {
            model.addAttribute("error", "Choose a password different from the current one.");
            return "customer-password";
        }

        acc.setPasswordHash(encoder.encode(newPassword));
        acc.setMustChangePassword(false);
        accounts.save(acc);
        return "redirect:/customer/dashboard?changed";
    }
}