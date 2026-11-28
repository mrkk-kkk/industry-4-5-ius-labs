package ua.kneu.creditconclusion.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.kneu.creditconclusion.dto.ActiveSession;
import ua.kneu.creditconclusion.dto.ConclusionResponse;
import ua.kneu.creditconclusion.dto.ConclusionUpdateRequest;
import ua.kneu.creditconclusion.dto.RegistrationForm;
import ua.kneu.creditconclusion.entity.ConclusionStatus;
import ua.kneu.creditconclusion.security.Roles;
import ua.kneu.creditconclusion.service.ConclusionService;
import ua.kneu.creditconclusion.service.UserService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** HTML-сторінки (Thymeleaf): реєстрація, вхід і сторінки для кожної ролі. */
@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ConclusionService conclusionService;
    private final SessionRegistry sessionRegistry;

    /** Дані для навігаційної панелі на кожній сторінці. */
    @ModelAttribute
    public void currentUser(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean loggedIn = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        Set<String> authorities = loggedIn
                ? auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet())
                : Set.of();
        // Spring Security 7 додає до authorities ще й пройдені фактори автентифікації (FACTOR_PASSWORD), тому ролі відбираються за префіксом
        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("currentUsername", loggedIn ? auth.getName() : null);
        model.addAttribute("currentRoles", authorities.stream().filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.toCollection(TreeSet::new)));
        model.addAttribute("currentFactors", authorities.stream().filter(a -> a.startsWith("FACTOR_"))
                .collect(Collectors.toCollection(TreeSet::new)));
        model.addAttribute("roleLabels", Roles.LABELS);
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registration")
    public String registrationForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "registration";
    }

    @PostMapping("/registration")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result) {
        if (!result.hasFieldErrors("password") && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Паролі не збігаються");
        }
        if (result.hasErrors()) {
            return "registration";
        }
        try {
            userService.register(form.getUsername(), form.getPassword());
        } catch (IllegalArgumentException e) {
            result.rejectValue("username", "exists", e.getMessage());
            return "registration";
        }
        return "redirect:/login?registered";
    }

    /** Кредитний аналітик: перегляд сформованих висновків. */
    @GetMapping("/user")
    public String userPage(Model model) {
        model.addAttribute("conclusions", conclusionService.findAll(null, null));
        return "user-page";
    }

    /** Керівник: висновки, що очікують рішення. */
    @GetMapping("/manager")
    public String managerPage(Model model) {
        List<ConclusionResponse> pending = new ArrayList<>(conclusionService.findAll(null, ConclusionStatus.UNDER_REVIEW));
        pending.addAll(conclusionService.findAll(null, ConclusionStatus.DRAFT));
        model.addAttribute("pending", pending);
        return "manager-page";
    }

    @PostMapping("/manager/conclusions/{id}/decision")
    public String decide(@PathVariable Long id, @RequestParam ConclusionStatus status,
                         Authentication auth, RedirectAttributes redirect) {
        if (status != ConclusionStatus.APPROVED && status != ConclusionStatus.REJECTED) {
            redirect.addFlashAttribute("error", "Недопустиме рішення");
            return "redirect:/manager";
        }
        try {
            ConclusionResponse c = conclusionService.findById(id);
            conclusionService.update(id, new ConclusionUpdateRequest(c.text(), status, null,
                    "Рішення керівника: " + auth.getName()));
            redirect.addFlashAttribute("message", "Висновок №" + id + ": "
                    + (status == ConclusionStatus.APPROVED ? "затверджено" : "відхилено"));
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/manager";
    }

    /** Адміністратор: користувачі, ролі та активні сесії. */
    @GetMapping("/admin")
    public String adminPage(Model model, HttpSession session) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("allRoles", Roles.ALL);
        model.addAttribute("sessions", activeSessions(session.getId()));
        return "admin-page";
    }

    @PostMapping("/admin/users/{id}/roles")
    public String updateRoles(@PathVariable Long id,
                              @RequestParam(name = "roles", required = false) List<String> roles,
                              Authentication auth, RedirectAttributes redirect) {
        try {
            String username = userService.updateRoles(id, roles == null ? Set.of() : new HashSet<>(roles), auth.getName());
            // нові ролі діють після повторного входу, тому сесії користувача завершуються
            int expired = username.equals(auth.getName()) ? 0 : expireSessions(username);
            redirect.addFlashAttribute("message", "Ролі користувача " + username + " змінено"
                    + (expired > 0 ? ", завершено сесій: " + expired : ""));
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/sessions/expire")
    public String expireSession(@RequestParam String sessionId, RedirectAttributes redirect) {
        SessionInformation info = sessionRegistry.getSessionInformation(sessionId);
        if (info != null) {
            info.expireNow();
            redirect.addFlashAttribute("message", "Сесію користувача " + username(info.getPrincipal()) + " завершено");
        }
        return "redirect:/admin";
    }

    /** Активні сесії з SessionRegistry (опціональна вимога: список активних користувачів). */
    private List<ActiveSession> activeSessions(String currentSessionId) {
        List<ActiveSession> result = new ArrayList<>();
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            for (SessionInformation info : sessionRegistry.getAllSessions(principal, false)) {
                result.add(new ActiveSession(username(principal), info.getSessionId(), info.getLastRequest(),
                        info.getSessionId().equals(currentSessionId)));
            }
        }
        result.sort(Comparator.comparing(ActiveSession::username));
        return result;
    }

    private int expireSessions(String username) {
        int count = 0;
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (username.equals(username(principal))) {
                for (SessionInformation info : sessionRegistry.getAllSessions(principal, false)) {
                    info.expireNow();
                    count++;
                }
            }
        }
        return count;
    }

    private static String username(Object principal) {
        return principal instanceof UserDetails ud ? ud.getUsername() : String.valueOf(principal);
    }
}
