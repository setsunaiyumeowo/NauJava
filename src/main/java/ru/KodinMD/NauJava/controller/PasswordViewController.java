package ru.KodinMD.NauJava.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import ru.KodinMD.NauJava.service.PasswordService;
import java.security.Principal;

@Controller
@RequestMapping("/view/passwords")
public class PasswordViewController {
    private final PasswordService passwordService;
    @Autowired
    public PasswordViewController(PasswordService passwordService){
        this.passwordService = passwordService;
    }
    @GetMapping("/list")
    public String passwordList(Model model, Principal principal){
        model.addAttribute("passwords", passwordService.findByOwner(principal.getName()));
        return "passwordsList";
    }
}
