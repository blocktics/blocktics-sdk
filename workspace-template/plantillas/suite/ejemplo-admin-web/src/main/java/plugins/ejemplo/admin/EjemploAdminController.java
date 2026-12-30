package plugins.ejemplo.admin;

import plugins.ejemplo.api.EjemploPermissions;
import plugins.ejemplo.api.EjemploService;
import io.blocktics.platform.api.PlatformAPI;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/** Pantalla de administración. Cada método declara su permiso con @PreAuthorize. */
@Controller
@RequestMapping("/admin/ejemplo")
public class EjemploAdminController {

    private final EjemploService service;
    private final PlatformAPI platform;

    public EjemploAdminController(EjemploService service, PlatformAPI platform) {
        this.service = service;
        this.platform = platform;
    }

    @GetMapping
    @PreAuthorize("@access.can('ejemplo:items:read')")
    public String list(Model model) {
        model.addAttribute("items", service.latest(instanceId(), 100));
        model.addAttribute("canManage", platform.hasPermission(EjemploPermissions.MANAGE));
        return "ejemplo/list";
    }

    @PostMapping
    @PreAuthorize("@access.can('ejemplo:items:manage')")
    public String add(@RequestParam String title, RedirectAttributes redirect) {
        try {
            service.add(instanceId(), title);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("ejemploError", e.getMessage());
        }
        return "redirect:/admin/ejemplo";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("@access.can('ejemplo:items:manage')")
    public String delete(@PathVariable UUID id) {
        service.delete(instanceId(), id);
        return "redirect:/admin/ejemplo";
    }

    private UUID instanceId() {
        return platform.currentTenant().instanceId();
    }
}
