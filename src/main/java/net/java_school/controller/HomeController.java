package net.java_school.controller;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class HomeController {
	
   private final MessageSource messageSource;
   
   public HomeController(MessageSource messageSource) {
	   this.messageSource = messageSource;
   }
   
	@GetMapping("/")
	public String index() {
		return "index";
	}
/*
	@RequestMapping("/403")
	public String accessDenied(HttpServletResponse response, Model model, Locale locale) {
		String message = messageSource.getMessage("error.403", null, "Access Denied.", locale);
		model.addAttribute("status", response.getStatus()); 
		model.addAttribute("message", message);
		return "error";
	}

	@RequestMapping("/404")
	public String notFound(HttpServletResponse response, Model model, Locale locale) {
		String message = messageSource.getMessage("error.404", null, "Page Not Found.", locale);
		model.addAttribute("status", response.getStatus()); 
		model.addAttribute("message", message);
		return "error";
	}

	@RequestMapping("/500")
	public String internalServerError(HttpServletResponse response, Model model) {
		model.addAttribute("status", response.getStatus()); 
		model.addAttribute("message", "Internal Server Error.");
		return "error";
	}
*/	
	@RequestMapping("/error")
	public String handleThrowable(HttpServletRequest request, HttpServletResponse response, Model model, Locale locale) {
		Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
		int statusCode;
		if (statusObj instanceof Integer code) {
			statusCode = code;
		} else if (response.getStatus() != HttpServletResponse.SC_OK) {
			statusCode = response.getStatus();
		} else {
			statusCode = 500;
		}
		String message = null;
		if (statusCode == 403) {
			message = messageSource.getMessage("error.403", null, "Access Denied.", locale);
		} else if (statusCode == 404) {
			message = messageSource.getMessage("error.404", null, "Page Not Found.", locale);
		} else {
			Throwable throwable = (Throwable) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
			message = (throwable != null) ? throwable.getMessage() : "";
		}
		
		model.addAttribute("statusCode", statusCode);
		model.addAttribute("message", message);
		
		return "error";
	}

	@GetMapping("/check-thread")
	public String checkThread() {
		boolean isVirtual = Thread.currentThread().isVirtual();
		String threadName = Thread.currentThread().toString();
 		System.out.printf("Is Virtual Thread? %b | Thread Info: %s", isVirtual, threadName);
		return "index";
	}
}
