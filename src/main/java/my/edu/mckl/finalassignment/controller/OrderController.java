package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.dataTransfer.OrderForm;
import my.edu.mckl.finalassignment.dataTransfer.OrderItemForm;
import my.edu.mckl.finalassignment.exception.InvalidOperationException;
import my.edu.mckl.finalassignment.exception.OutOfStockException;
import my.edu.mckl.finalassignment.model.Order;
import my.edu.mckl.finalassignment.model.OrderStatus;
import my.edu.mckl.finalassignment.service.BagSizeService;
import my.edu.mckl.finalassignment.service.CustomerService;
import my.edu.mckl.finalassignment.service.GrindOptionService;
import my.edu.mckl.finalassignment.service.OrderService;
import my.edu.mckl.finalassignment.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final String FORM_VIEW = "order/form";

    private final OrderService orderService;
    private final CustomerService customerService;
    // The dropdown data now comes from the services (not the repositories),
    // so the controller never touches the database layer directly.
    private final ProductService productService;
    private final BagSizeService bagSizeService;
    private final GrindOptionService grindOptionService;

    public OrderController(OrderService orderService,
                           CustomerService customerService,
                           ProductService productService,
                           BagSizeService bagSizeService,
                           GrindOptionService grindOptionService) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.productService = productService;
        this.bagSizeService = bagSizeService;
        this.grindOptionService = grindOptionService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.findByStatus(status));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "order/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        OrderForm form = new OrderForm();
        form.getItems().add(new OrderItemForm()); // start with one empty item line
        model.addAttribute("orderForm", form);
        addFormOptions(model);
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("orderForm") OrderForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormOptions(model);
            return FORM_VIEW;
        }
        try {
            Order order = orderService.createOrder(form);
            redirectAttributes.addFlashAttribute("successMessage", "Order #" + order.getOrdersId() + " was created.");
            return "redirect:/orders/" + order.getOrdersId();
        } catch (OutOfStockException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            addFormOptions(model);
            return FORM_VIEW;
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        model.addAttribute("statuses", OrderStatus.values());
        return "order/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            orderService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Order status changed to " + status + ".");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.deleteOrder(id);
        redirectAttributes.addFlashAttribute("successMessage", "Order #" + id + " was deleted.");
        return "redirect:/orders";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("products", productService.findAll());
        model.addAttribute("bagSizes", bagSizeService.findAll());
        model.addAttribute("grindOptions", grindOptionService.findAll());
    }
}
