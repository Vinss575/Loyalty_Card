package Loyalty.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.SecureRandom;

@Controller
public class OwnerAccountController {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CustomerAccountRepository accounts;
    private final PasswordEncoder encoder;

    public OwnerAccountController(CustomerAccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @PostMapping("/owner/customers/{id}/reset-password")
    @Transactional
    public String reset(@PathVariable Long id, RedirectAttributes ra) {
        CustomerAccount acc = accounts.findByCustomerId(id).orElse(null);
        if (acc == null) {
            ra.addFlashAttribute("error", "This customer has not created an online account yet.");
            return "redirect:/owner/customers/" + id;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        String temp = sb.toString();
        acc.setPasswordHash(encoder.encode(temp));
        acc.setMustChangePassword(true);
        accounts.save(acc);
        ra.addFlashAttribute("tempPassword", temp);
        ra.addFlashAttribute("tempPhone", acc.getPhone());
        return "redirect:/owner/customers/" + id;
    }
}