package org.example.lab4.controller;

import org.example.lab4.model.ApplicationRequest;
import org.example.lab4.repository.ApplicationRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ApplicationRequestRepository applicationRequestRepository;

    @GetMapping(value = "/")
    public String index(Model model) {
        List<ApplicationRequest> requests = applicationRequestRepository.findAll();
        model.addAttribute("requests", requests);
        return "index";
    }

    @GetMapping(value = "/pending-requests")
    public String pendingRequests(Model model) {
        List<ApplicationRequest> pendingRequests = applicationRequestRepository.findByHandledFalse();
        model.addAttribute("requests", pendingRequests);
        return "pending-requests";
    }

    @GetMapping(value = "/processed-requests")
    public String processedRequests(Model model) {
        List<ApplicationRequest> processedRequests = applicationRequestRepository.findByHandledTrue();
        model.addAttribute("requests", processedRequests);
        return "processed-requests";
    }

    @GetMapping(value = "/add-request")
    public String addRequestPage() {
        return "add-request";
    }

    @PostMapping(value = "/add-request")
    public String addRequest(@RequestParam(name = "user_name") String userName,
                             @RequestParam(name = "course_name") String courseName,
                             @RequestParam(name = "commentary") String commentary,
                             @RequestParam(name = "phone") String phone) {
        ApplicationRequest request = new ApplicationRequest();
        request.setUserName(userName);
        request.setCourseName(courseName);
        request.setCommentary(commentary);
        request.setPhone(phone);
        request.setHandled(false);
        applicationRequestRepository.save(request);
        return "redirect:/";
    }

    @GetMapping(value = "/details/{requestId}")
    public String details(Model model, @PathVariable(name = "requestId") Long id) {
        ApplicationRequest request = applicationRequestRepository.findById(id).orElse(null);
        model.addAttribute("request", request);
        return "details";
    }

    @PostMapping(value = "/save-request")
    public String saveRequest(@RequestParam(name = "id") Long id,
                              @RequestParam(name = "user_name") String userName,
                              @RequestParam(name = "course_name") String courseName,
                              @RequestParam(name = "commentary") String commentary,
                              @RequestParam(name = "phone") String phone,
                              @RequestParam(name = "handled") boolean handled) {
        ApplicationRequest request = applicationRequestRepository.findById(id).orElse(null);
        if (request != null) {
            request.setUserName(userName);
            request.setCourseName(courseName);
            request.setCommentary(commentary);
            request.setPhone(phone);
            request.setHandled(handled);
            applicationRequestRepository.save(request);
            return "redirect:/details/" + id;
        }
        return "redirect:/";
    }

    @PostMapping(value = "/process-request")
    public String processRequest(@RequestParam(name = "id") Long id) {
        ApplicationRequest request = applicationRequestRepository.findById(id).orElse(null);
        if (request != null) {
            request.setHandled(true);
            applicationRequestRepository.save(request);
        }
        return "redirect:/details/" + id;
    }

    @PostMapping(value = "/delete-request")
    public String deleteRequest(@RequestParam(name = "id") Long id) {
        applicationRequestRepository.deleteById(id);
        return "redirect:/";
    }
}

