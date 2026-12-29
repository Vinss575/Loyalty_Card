package Loyalty.card;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/owner/customers")
public class OwnerRewardController {

    private final RewardRepository rewardRepository;

    public OwnerRewardController(RewardRepository rewardRepository) {
        this.rewardRepository = rewardRepository;
    }

    @PostMapping("/{customerId}/rewards/{rewardId}/redeem")
    public String redeem(@PathVariable Long customerId,
                         @PathVariable Long rewardId,
                         RedirectAttributes redirect) {
        Optional<Reward> found = rewardRepository.findById(rewardId);

        if (found.isEmpty() || !found.get().getCustomerId().equals(customerId)) {
            redirect.addFlashAttribute("error", "Reward not found.");
        } else if (found.get().getStatus() != RewardStatus.AVAILABLE) {
            redirect.addFlashAttribute("error", "This reward was already redeemed.");
        } else {
            Reward reward = found.get();
            reward.redeem();
            rewardRepository.save(reward);
            redirect.addFlashAttribute("message", "Reward redeemed.");
        }
        return "redirect:/owner/customers/" + customerId;
    }
}