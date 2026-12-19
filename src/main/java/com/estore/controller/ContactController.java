package com.estore.controller;

import com.estore.model.ContactMessage;
import com.estore.repository.ContactMessageRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contact")
public class ContactController {

    private final ContactMessageRepository contactMessageRepository;

    public ContactController(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    @GetMapping
    public String showContact(Model model) {
        model.addAttribute("activePage", "contact");
        return "contact";
    }

    @PostMapping
    public String submitContact(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("subject") String subject,
            @RequestParam("message") String message,
            RedirectAttributes redirectAttributes) {
        if (name.isBlank() || email.isBlank() || subject.isBlank() || message.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all fields before sending your message.");
            return "redirect:/contact";
        }

        ContactMessage contactMessage = new ContactMessage();
        contactMessage.setName(name.trim());
        contactMessage.setEmail(email.trim());
        contactMessage.setSubject(subject.trim());
        contactMessage.setMessage(message.trim());
        contactMessageRepository.save(contactMessage);

        redirectAttributes.addFlashAttribute("successMessage", "Your message has been received! Our support team will reply shortly.");
        return "redirect:/contact";
    }
}
