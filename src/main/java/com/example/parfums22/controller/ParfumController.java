package com.example.parfums22.controllers;

import com.example.parfums22.entities.Genre;
import com.example.parfums22.entities.Parfum;
import com.example.parfums22.service.ParfumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/parfums")
public class ParfumController {

    @Autowired
    private ParfumService parfumService;

    // Affichage avec pagination
    @RequestMapping("/Liste")
    public String listeParfums(ModelMap modelMap,
                               @RequestParam(name="page", defaultValue="0") int page,
                               @RequestParam(name="size", defaultValue="2") int size) {

        Page<Parfum> parfumsPage = parfumService.getAllParfumsParPage(page, size);
        List<Parfum> parfums = parfumsPage.getContent();

        int totalPages = parfumsPage.getTotalPages(); // nombre total de pages

        modelMap.addAttribute("parfums", parfums);
        modelMap.addAttribute("pages", new int[totalPages]); // pour générer les boutons
        modelMap.addAttribute("currentPage", page);
        modelMap.addAttribute("size", size);

        return "ListeParfum"; // le template Thymeleaf
    }

    @RequestMapping("/showCreate")
    public String showCreate(ModelMap modelMap) {
        List<Genre> genres = parfumService.getAllGenres();
        modelMap.addAttribute("parfum", new Parfum());
        modelMap.addAttribute("mode", "new");
        modelMap.addAttribute("genres", genres);
        modelMap.addAttribute("page", 0);
        modelMap.addAttribute("size", 2);
        return "formParfum";
    }
    @RequestMapping("/saveParfum")
    public String saveParfum(
            @Valid Parfum parfum,
            BindingResult bindingResult,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "2") int size) {

        int currentPage;
        boolean isNew = false;

        if (bindingResult.hasErrors())
            return "formParfum";

        if (parfum.getId() == null)
            isNew = true;

        parfumService.saveParfum(parfum);

        if (isNew) {
            Page<Parfum> parfums = parfumService.getAllParfumsParPage(page, size);
            currentPage = parfums.getTotalPages() - 1;
        } else {
            currentPage = page;
        }
        return "redirect:/parfums/Liste?page=" + currentPage + "&size=" + size;

    }

    // Suppression
    @RequestMapping("/supprimerParfum")
    public String supprimerProduit(@RequestParam("id") Long id,
                                   @RequestParam(name="page", defaultValue="0") int page,
                                   @RequestParam(name="size", defaultValue="2") int size) {
        parfumService.deleteParfumById(id);

        Page<Parfum> parfs = parfumService.getAllParfumsParPage(page, size);

        // ✅ Si la page est vide après suppression, on recule d'une page
        int currentPage = page;
        if (parfs.getContent().isEmpty() && page > 0) {
            currentPage = page - 1;
        }

        return "redirect:/parfums/Liste?page=" + currentPage + "&size=" + size;
    }

    // Formulaire de modification
    @RequestMapping("/modifierParfum")
    public String editerParfum(@RequestParam("id") Long id,
                               @RequestParam(name="page", defaultValue="0") int page,
                               @RequestParam(name="size", defaultValue="2") int size,
                               ModelMap modelMap) {
        Parfum p = parfumService.getParfum(id);
        List<Genre> genres = parfumService.getAllGenres();

        modelMap.addAttribute("parfum", p);
        modelMap.addAttribute("mode", "edit");
        modelMap.addAttribute("genres", genres);
        modelMap.addAttribute("page", page);
        modelMap.addAttribute("size", size);

        return "formParfum";
    }

    @RequestMapping("/updateParfum")
    public String updateParfum(@ModelAttribute("parfum") Parfum parfum,
                               ModelMap modelMap) {
        parfumService.updateParfum(parfum);
        List<Parfum> parfums = parfumService.getAllParfums();
        modelMap.addAttribute("parfums", parfums);
        return "ListeParfum";
    }
}