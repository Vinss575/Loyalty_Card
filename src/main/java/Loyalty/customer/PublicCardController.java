package Loyalty.customer;

import Loyalty.card.CardStatus;
import Loyalty.card.LoyaltyCard;
import Loyalty.card.LoyaltyCardRepository;
import Loyalty.card.RewardRepository;
import Loyalty.card.RewardStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PublicCardController {

    private final CustomerRepository customerRepository;
    private final LoyaltyCardRepository cardRepository;
    private final RewardRepository rewardRepository;

    public PublicCardController(CustomerRepository customerRepository,
                                LoyaltyCardRepository cardRepository,
                                RewardRepository rewardRepository) {
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
        this.rewardRepository = rewardRepository;
    }

    @GetMapping("/c/{publicId}")
    public String card(@PathVariable String publicId, Model model) {
        Customer customer = customerRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        LocalDateTime now = LocalDateTime.now();
        List<LoyaltyCard> cards = cardRepository.findByCustomerIdOrderByCycleNumberDesc(customer.getId());
        LoyaltyCard activeCard = cards.stream()
                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
                .filter(c -> c.getExpiryTime() == null || c.getExpiryTime().isAfter(now))
                .findFirst()
                .orElse(null);

        long availableRewards = rewardRepository.findByCustomerIdOrderByEarnedAtDesc(customer.getId())
                .stream()
                .filter(r -> r.getStatus() == RewardStatus.AVAILABLE)
                .count();

        String firstName = customer.getName().trim().split("\\s+")[0];

        model.addAttribute("publicId", publicId);
        model.addAttribute("firstName", firstName);
        model.addAttribute("activeCard", activeCard);
        model.addAttribute("availableRewards", availableRewards);
        return "card-public";
    }

    @GetMapping(value = "/c/{publicId}/manifest.json", produces = "application/manifest+json")
    @ResponseBody
    public Map<String, Object> manifest(@PathVariable("publicId") String publicId) {
        customerRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String card = "/c/" + publicId;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", "Chintamani Bakers");
        m.put("short_name", "Chintamani");
        m.put("description", "Your Chintamani Bakers loyalty card");
        m.put("id", card);
        m.put("start_url", card);
        m.put("display", "standalone");
        m.put("background_color", "#fbf3e4");
        m.put("theme_color", "#fbf3e4");
        m.put("icons", List.of(
                Map.of("src", "/icons/icon-192.png", "sizes", "192x192", "type", "image/png"),
                Map.of("src", "/icons/icon-512.png", "sizes", "512x512", "type", "image/png")));
        return m;
    }
}