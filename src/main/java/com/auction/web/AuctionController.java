package com.auction.web;

import com.auction.domain.Auction;
import com.auction.service.AuctionService;
import com.auction.web.form.AuctionForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/auctions")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("auctions", auctionService.findAll());
        return "auctions/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("auction", auctionService.getWithLots(id));
        return "auctions/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("auctionForm", new AuctionForm());
        model.addAttribute("auctionId", null);
        return "auctions/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("auctionForm") AuctionForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        checkDates(form, result);
        if (result.hasErrors()) {
            model.addAttribute("auctionId", null);
            return "auctions/form";
        }
        Auction saved = auctionService.create(form);
        redirect.addFlashAttribute("flashSuccess", "flash.auction.created");
        return "redirect:/auctions/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("auctionForm", auctionService.formFor(id));
        model.addAttribute("auctionId", id);
        return "auctions/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("auctionForm") AuctionForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        checkDates(form, result);
        if (result.hasErrors()) {
            model.addAttribute("auctionId", id);
            return "auctions/form";
        }
        auctionService.update(id, form);
        redirect.addFlashAttribute("flashSuccess", "flash.auction.updated");
        return "redirect:/auctions/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        auctionService.delete(id);
        redirect.addFlashAttribute("flashSuccess", "flash.auction.deleted");
        return "redirect:/auctions";
    }

    private void checkDates(AuctionForm form, BindingResult result) {
        if (!auctionService.endsAfterStart(form)) {
            result.rejectValue("endsAt", "auction.endsAt.afterStart");
        }
    }
}