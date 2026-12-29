package Loyalty.card;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owner/customers")
public class OwnerCorrectionController {

    private final CorrectionService correctionService;

    public OwnerCorrectionController(CorrectionService correctionService) {
        this.correctionService = correctionService;
    }

    @PostMapping("/{customerId}/reverse-latest")
    public String reverse(@PathVariable Long customerId,
                          @RequestParam String reason,
                          RedirectAttributes redirect) {
        try {
            Purchase p = correctionService.reverseLatestPurchase(customerId, reason);
            redirect.addFlashAttribute("message", "Bill " + p.getBillReference() + " was reversed.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/owner/customers/" + customerId;
    }
}