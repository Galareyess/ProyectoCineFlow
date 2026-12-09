package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Producto;
import com.proyecto.gestorcine.service.ComboService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class KioskoWebAdminController {

    private final ComboService comboService;

    public KioskoWebAdminController(
            ComboService comboService) {
        this.comboService = comboService;
    }

    // MOSTRAR PRODUCTOS
    @GetMapping("/admin/kiosko")
    public String kiosko(Model model, HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        cargarDatosKiosko(model);
        return "admin_fragments/kiosko :: kiosko";
    }

    // REGISTRAR PRODUCTO
    @PostMapping("/admin/kiosko")
    public String registrarProducto(
            @ModelAttribute Producto producto,
            Model model,
            HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        comboService.save(producto);
        cargarDatosKiosko(model);
        return "admin_fragments/kiosko :: kiosko";
    }

    // CARGAR PRODUCTO PARA EDITAR
    @GetMapping("/admin/kiosko/{id}/editar")
    public String editarProducto(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        model.addAttribute("producto", comboService.findById(id));
        return "admin_fragments/kiosko :: formularioEdicionProducto";
    }

    // ACTUALIZAR PRODUCTO
    @PostMapping("/admin/kiosko/{id}/editar")
    public String actualizarProducto(
            @PathVariable Integer id,
            @ModelAttribute Producto producto,
            Model model,
            HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        comboService.findById(id);
        producto.setCodigoProducto(id);
        comboService.save(producto);
        cargarDatosKiosko(model);
        return "admin_fragments/kiosko :: kiosko";
    }

    // ELIMINAR PRODUCTO
    @PostMapping("/admin/kiosko/{id}/eliminar")
    public String eliminarProducto(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        comboService.delete(id);
        cargarDatosKiosko(model);
        return "admin_fragments/kiosko :: kiosko";
    }

    // DESCONTAR STOCK
    @PostMapping("/admin/kiosko/{id}/descontar")
    public String descontarStock(
            @PathVariable Integer id,
            @RequestParam int cantidad,
            Model model,
            HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a descontar debe ser mayor a cero.");
        }
        comboService.descontarStock(id, cantidad);
        cargarDatosKiosko(model);
        return "admin_fragments/kiosko :: kiosko";
    }

    // CARGAR DATOS DEL KIOSKO
    private void cargarDatosKiosko(Model model) {
        model.addAttribute("productos", comboService.findAll());
        model.addAttribute("producto", new Producto());
    }
}
