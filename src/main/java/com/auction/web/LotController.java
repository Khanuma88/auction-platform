package com.auction.web;

import com.auction.domain.Lot;
import com.auction.service.AuctionService;
import com.auction.service.LotService;
import com.auction.web.form.LotForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class LotController {

    private final LotService lotService;
    private final AuctionService auctionService;

    public LotController(LotService lotService, AuctionService auctionService) {
        this.lotService = lotService;
        this.auctionService = auctionService;
    }

    @GetMapping("/auctions/{auctionId}/lots/new")
    public String createForm(@PathVariable Long auctionId, Model model) {
        prepareForm(model, auctionId, null);
        model.addAttribute("lotForm", new LotForm());
        return "lots/form";
    }

    @PostMapping("/auctions/{auctionId}/lots")
    public String create(@PathVariable Long auctionId, @Valid @ModelAttribute("lotForm") LotForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, auctionId, null);
            return "lots/form";
        }
        lotService.create(auctionId, form);
        redirect.addFlashAttribute("flashSuccess", "flash.lot.created");
        return "redirect:/auctions/" + auctionId;
    }

    @GetMapping("/lots/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Lot lot = lotService.getWithAuction(id);
        prepareForm(model, lot.getAuction().getId(), id);
        model.addAttribute("lotForm", lotService.formFor(id));
        return "lots/form";
    }

    @PostMapping("/lots/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("lotForm") LotForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, lotService.getWithAuction(id).getAuction().getId(), id);
            return "lots/form";
        }
        Long auctionId = lotService.update(id, form);
        redirect.addFlashAttribute("flashSuccess", "flash.lot.updated");
        return "redirect:/auctions/" + auctionId;
    }

    @PostMapping("/lots/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long auctionId = lotService.delete(id);
        redirect.addFlashAttribute("flashSuccess", "flash.lot.deleted");
        return "redirect:/auctions/" + auctionId;
    }

    private void prepareForm(Model model, Long auctionId, Long lotId) {
        model.addAttribute("auction", auctionService.getWithLots(auctionId));
        model.addAttribute("lotId", lotId);
        model.addAttribute("categories", lotService.allCategories());
    }
}