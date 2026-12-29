package Loyalty.customer;

import Loyalty.card.CardStatus;
import Loyalty.card.LoyaltyCard;
import Loyalty.card.LoyaltyCardRepository;
import Loyalty.card.RewardRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/owner/customers")
public class OwnerCustomerController {

    private final CustomerRepository customerRepository;
    private final LoyaltyCardRepository cardRepository;
    private final RewardRepository rewardRepository;

    public OwnerCustomerController(CustomerRepository customerRepository,
                                   LoyaltyCardRepository cardRepository,
                                   RewardRepository rewardRepository) {
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
        this.rewardRepository = rewardRepository;
    }

    @GetMapping("/new")
    public String newCustomerForm() {
        return "customer-add";
    }

    @PostMapping
    public String addCustomer(@RequestParam String name,
                              @RequestParam String mobile,
                              Model model,
                              RedirectAttributes redirect) {
        String cleanName = name.trim();
        String cleanMobile = mobile.trim();

        if (cleanName.isEmpty()) {
            return fail(model, "Name is required.", cleanName, cleanMobile);
        }
        if (!cleanMobile.matches("[6-9][0-9]{9}")) {
            return fail(model, "Enter a valid 10-digit mobile number.", cleanName, cleanMobile);
        }
        if (customerRepository.findByMobile(cleanMobile).isPresent()) {
            return fail(model, "A customer with this mobile number already exists.", cleanName, cleanMobile);
        }

        try {
            Customer saved = customerRepository.save(new Customer(cleanName, cleanMobile));
            redirect.addFlashAttribute("message", "Customer added.");
            return "redirect:/owner/customers/" + saved.getId();
        } catch (DataIntegrityViolationException e) {
            return fail(model, "A customer with this mobile number already exists.", cleanName, cleanMobile);
        }
    }

    @GetMapping("/search")
    public String search(@RequestParam String mobile, RedirectAttributes redirect) {
        Optional<Customer> found = customerRepository.findByMobile(mobile.trim());
        if (found.isPresent()) {
            return "redirect:/owner/customers/" + found.get().getId();
        }
        redirect.addFlashAttribute("error", "No customer found with that mobile number.");
        return "redirect:/owner/dashboard";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isEmpty()) {
            redirect.addFlashAttribute("error", "Customer not found.");
            return "redirect:/owner/dashboard";
        }
        List<LoyaltyCard> cards = cardRepository.findByCustomerIdOrderByCycleNumberDesc(id);
        LoyaltyCard activeCard = cards.stream()
                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
                .findFirst()
                .orElse(null);

        model.addAttribute("customer", customer.get());
        model.addAttribute("cards", cards);
        model.addAttribute("activeCard", activeCard);
        model.addAttribute("rewards", rewardRepository.findByCustomerIdOrderByEarnedAtDesc(id));
        return "customer-view";
    }

    private String fail(Model model, String error, String name, String mobile) {
        model.addAttribute("error", error);
        model.addAttribute("name", name);
        model.addAttribute("mobile", mobile);
        return "customer-add";
    }
}