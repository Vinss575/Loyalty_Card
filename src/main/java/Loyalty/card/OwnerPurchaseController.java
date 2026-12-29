package Loyalty.card;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owner/customers")
public class OwnerPurchaseController {

    private final StampService stampService;

    public OwnerPurchaseController(StampService stampService) {
        this.stampService = stampService;
    }

    @PostMapping("/{id}/purchases")
    public String addPurchase(@PathVariable Long id,
                              @RequestParam String billReference,
                              @RequestParam int quantity,
                              RedirectAttributes redirect) {
        String bill = billReference.trim();
        if (bill.isEmpty() || quantity < 1) {
            redirect.addFlashAttribute("error", "Enter a bill reference and a quantity of at least 1.");
            return "redirect:/owner/customers/" + id;
        }
        try {
            stampService.recordPurchase(id, bill, quantity);
            redirect.addFlashAttribute("message", quantity + " stamp(s) recorded for bill " + bill + ".");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/owner/customers/" + id;
    }
}