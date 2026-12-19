package mx.unam.aragon.controller;

import mx.unam.aragon.dto.CreateProductDTO;
import mx.unam.aragon.dto.CreateSupplierDTO;
import mx.unam.aragon.dto.CreateUserDTO;
import mx.unam.aragon.dto.PurchaseDTO;
import mx.unam.aragon.entity.*;
import mx.unam.aragon.repository.*;
import mx.unam.aragon.services.EmailService;
import mx.unam.aragon.services.PdfGenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Controller
// @RequestMapping("/admin")
public class HomeController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final ClientRepository clientRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final PurchaseRepository purchaseRepository;

    @Autowired
    public HomeController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          SupplierRepository supplierRepository,
                          ProductRepository productRepository,
                          ClientRepository clientRepository,
                          PurchaseItemRepository purchaseItemRepository,
                          PurchaseRepository purchaseRepository,
                          PaymentMethodRepository paymentMethodRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.clientRepository = clientRepository;
        this.purchaseItemRepository = purchaseItemRepository;
        this.purchaseRepository = purchaseRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("users", userRepository.findAll());
        return "admin/dashboard";
    }

    @PostMapping("/admin/updateProduct")
    public String updateProduct(Long id, String name, String sku,
                                Float salePrice, Float costPrice,
                                Integer stock) {
        ProductEntity product = productRepository.findById(id).orElseThrow();
        product.setName(name);
        product.setSku(sku);
        product.setSalePrice(salePrice);
        product.setCostPrice(costPrice);
        product.setStock(stock);
        productRepository.save(product);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/createProduct")
    public String createProduct(CreateProductDTO createProductDTO) {
        ProductEntity product = new ProductEntity();
        product.setName(createProductDTO.getName());
        product.setSku(createProductDTO.getSku());
        product.setSalePrice(createProductDTO.getSalePrice());
        product.setCostPrice(createProductDTO.getCostPrice());
        product.setStock(createProductDTO.getStock());

        productRepository.save(product);

        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/updateSupplier")
    public String updateSupplier(Long id, String name, String contactPerson,
                                String email, String phoneNumber) {
        SupplierEntity supplier = supplierRepository.findById(id).orElseThrow();
        supplier.setName(name);
        supplier.setContactPerson(contactPerson);
        supplier.setEmail(email);
        supplier.setPhoneNumber(phoneNumber);

        supplierRepository.save(supplier);
        return "redirect:/admin/dashboard";
    }


    @PostMapping("/admin/createSupplier")
    public String createSupplier(CreateSupplierDTO createSupplierDTO) {
        SupplierEntity supplier = new SupplierEntity();
        supplier.setName(createSupplierDTO.getName());
        supplier.setContactPerson(createSupplierDTO.getContactPerson());
        supplier.setEmail(createSupplierDTO.getEmail());
        supplier.setPhoneNumber(createSupplierDTO.getNumber());

        supplierRepository.save(supplier);

        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/createUser")
    public String createUser(CreateUserDTO createUserDTO) {
        UserEntity user = new UserEntity();
        user.setUsername(createUserDTO.getUsername());
        user.setEmail(createUserDTO.getEmail());
        user.setName(createUserDTO.getFullname());
        user.setPassword(passwordEncoder.encode(createUserDTO.getPassword()));
        user.setEnabled(true);

        Set<RoleEntity> roles = new HashSet<>();
        for (String  roleName : createUserDTO.getRoles()) {
            RoleEntity role = roleRepository.findByName(roleName);
            if (role != null) {
                roles.add(role);
            }
        }
        user.setRoles(roles);

        userRepository.save(user);

        return "redirect:/admin/dashboard";
    }


    @PostMapping("/admin/updateUser")
    public String updateUser(Long id, String userName, String passwordHash,
                             String fullName, boolean enabled) {
        UserEntity user = userRepository.findById(id).orElseThrow();
        user.setEnabled(enabled);


        userRepository.save(user);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cajero/sales-point")
    public String cajeroSalesPoint(Model model) {
        List<ProductEntity> allProducts = productRepository.findAll();
        model.addAttribute("allProducts", allProducts); // Corregido: "allProducts"

        PurchaseDTO purchaseDTO = new PurchaseDTO();
        // Pre-poblar los items en el DTO para que coincidan con los productos mostrados
        if (allProducts != null) {
            List<PurchaseDTO.PurchaseItemDTO> items = new ArrayList<>();
            for (ProductEntity product : allProducts) {
                PurchaseDTO.PurchaseItemDTO itemDTO = new PurchaseDTO.PurchaseItemDTO();
                itemDTO.setProductID(product.getId()); // Pre-asigna el ID del producto
                itemDTO.setQuantity(0); // Inicializa la cantidad a 0
                items.add(itemDTO);
            }
            purchaseDTO.setItems(items);
        } else {
            purchaseDTO.setItems(new ArrayList<>()); // Lista vacía si no hay productos
        }
        model.addAttribute("purchaseDTO", purchaseDTO); // Corregido: "purchaseDTO"

        model.addAttribute("clients", clientRepository.findAll());
        // Para paymentOptions, si quieres usar el nombre como valor y texto:
        model.addAttribute("paymentOptions", paymentMethodRepository.findAll()); // Corregido: "paymentOptions"
        // La plantilla usará toString() o puedes ser más específico.

        // Estos no parecían ser usados directamente en el formulario de sales-point que me mostraste antes,
        // pero los mantengo por si acaso o si el error está en otra parte de la plantilla.
        // model.addAttribute("suppliers", supplierRepository.findAll());
        // model.addAttribute("users", userRepository.findAll());
        return "cajero/sales-point";
    }


    private void repopulateSalesPointModel(Model model, PurchaseDTO purchaseDTO) {
        model.addAttribute("allProducts", productRepository.findAll());
        model.addAttribute("clients", clientRepository.findAll());
        List<String> paymentOptions = List.of("Efectivo", "Tarjeta de Crédito", "Tarjeta de Débito", "Transferencia", "Otro");
        model.addAttribute("paymentOptions", paymentOptions);
        model.addAttribute("purchaseDTO", purchaseDTO); // Devuelve el DTO con los datos ingresados por el usuario
    }

    @Autowired
    private PdfGenService pdfGenService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/cajero/processPurchase")
    public String processPurchase(PurchaseDTO purchaseDTO, Model model) {
        if (purchaseDTO.getClientID() == null || purchaseDTO.getPaymentMethod() == null || purchaseDTO.getPaymentMethod().trim().isEmpty()) {
            model.addAttribute("errorMessage", "Cliente y método de pago son requeridos.");
            repopulateSalesPointModel(model, purchaseDTO);
            return "cajero/sales-point";
        }

        List<PurchaseDTO.PurchaseItemDTO> purchasedItems = purchaseDTO.getItems().stream()
                .filter(item -> item.getProductID() != null && item.getQuantity() != null && item.getQuantity() > 0)
                .collect(Collectors.toList());

        if (purchasedItems.isEmpty()) {
            model.addAttribute("errorMessage", "No se seleccionaron productos o cantidades válidas para la compra.");
            repopulateSalesPointModel(model, purchaseDTO);
            return "cajero/sales-point";
        }

        Optional<ClientEntity> clientOpt = clientRepository.findById(purchaseDTO.getClientID());

        if (clientOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Cliente no válido.");
            repopulateSalesPointModel(model, purchaseDTO);
            return "cajero/sales-point";
        }

        PurchaseEntity purchase = new PurchaseEntity();
        purchase.setClient(clientOpt.get());
        purchase.setPaymentMethod(purchaseDTO.getPaymentMethod());

        double totalAmount = 0;
        Set<PurchaseItemEntity> purchaseItemsEntities = new HashSet<>();

        for (PurchaseDTO.PurchaseItemDTO itemDTO : purchasedItems) { // Iterar sobre los items filtrados
            Optional<ProductEntity> productOpt = productRepository.findById(itemDTO.getProductID());
            if (productOpt.isEmpty()) {
                model.addAttribute("errorMessage", "Producto no encontrado: ID " + itemDTO.getProductID());
                repopulateSalesPointModel(model, purchaseDTO);
                return "cajero/sales-point";
            }

            ProductEntity product = productOpt.get();
            if (product.getStock() < itemDTO.getQuantity()) {
                model.addAttribute("errorMessage", "Stock insuficiente para el producto: " + product.getName() + ". Solicitados: " + itemDTO.getQuantity() + ", Disponible: " + product.getStock());
                repopulateSalesPointModel(model, purchaseDTO);
                return "cajero/sales-point";
            }

            product.setStock(product.getStock() - itemDTO.getQuantity());

            PurchaseItemEntity purchaseItem = new PurchaseItemEntity();
            purchaseItem.setProduct(product);
            purchaseItem.setQuantity(itemDTO.getQuantity());
            // purchaseItem.setPurchase(purchase); // Se asignará después de guardar la compra principal
            purchaseItemsEntities.add(purchaseItem);

            totalAmount += product.getSalePrice() * itemDTO.getQuantity();
        }

        purchase.setTotalAmount(totalAmount);
        PurchaseEntity savedPurchase = purchaseRepository.save(purchase); // Guardar la compra principal

        // Ahora que la compra está guardada y tiene un ID, actualiza los productos y guarda los items de compra
        for (PurchaseItemEntity itemEntity : purchaseItemsEntities) {
            productRepository.save(itemEntity.getProduct()); // Guardar el producto con stock actualizado
            itemEntity.setPurchase(savedPurchase); // Asignar la compra guardada
            purchaseItemRepository.save(itemEntity); // Guardar el item de compra
        }


        ClientEntity client = null;
        if (purchaseDTO.getClientID() != null) {
            // Suponiendo que tu ClientRepository puede devolver un Optional o null
            if (clientOpt.isPresent()) {
                client = clientOpt.get();
            } else {
                // Manejar el caso donde el cliente no se encuentra, si es crítico
                System.err.println("Cliente con ID " + purchaseDTO.getClientID() + " no encontrado.");
                // Podrías lanzar una excepción o proceder sin datos del cliente en el PDF
            }
        }


        try {
            byte[] pdfBytes = pdfGenService.generatePurchasePdf(purchaseDTO, client);

            // Enviar el correo si tenemos los datos del cliente y el PDF
            if (client != null && client.getEmail() != null && !client.getEmail().isEmpty() && pdfBytes != null) {
                String subject = "Recibo de tu compra en El Zorro";
                String body = "<html><body>" +
                        "<h1>¡Gracias por tu compra, " + client.getFirstName() + "!</h1>" +
                        "<p>Adjunto encontrarás el recibo de tu compra.</p>" +
                        "<p>Saludos,<br/>El equipo de El Zorro</p>" +
                        "</body></html>";
                String pdfFilename = "recibo_compra_" + System.currentTimeMillis() + ".pdf"; // Nombre dinámico para el adjunto

                emailService.sendPurchaseReceiptEmail(client.getEmail(), subject, body, pdfBytes, pdfFilename);

                // Considera añadir un mensaje de éxito al modelo para la vista,
                // indicando que el recibo fue enviado por correo.
                // model.addAttribute("emailSentMessage", "El recibo ha sido enviado a tu correo.");

            } else {
                if (client == null || client.getEmail() == null || client.getEmail().isEmpty()) {
                    System.err.println("No se pudo enviar el correo: email del cliente no disponible.");
                    // Quizás añadir un mensaje de advertencia al modelo para la vista
                    // model.addAttribute("emailWarningMessage", "No se pudo enviar el recibo por correo (email no disponible).");
                }
                if (pdfBytes == null) {
                    System.err.println("No se pudo enviar el correo: PDF no generado.");
                }
            }

            // Aquí podrías guardar el PDF en el servidor si aún lo necesitas hacer
            // FileOutputStream fos = new FileOutputStream("recibo_venta_" + new Date().getTime() + ".pdf");
            // fos.write(pdfBytes);
            // fos.close();

            // Redirigir a una página de éxito, posiblemente con mensajes
            // return "redirect:/cajero/sales-point?success";

            // Ahora tienes los bytes del PDF. El siguiente paso sería:
            // 1. Guardarlo en un archivo (si es necesario temporalmente o para registro)
            //    Ejemplo:
            //    FileOutputStream fos = new FileOutputStream("recibo_venta_" + new Date().getTime() + ".pdf");
            //    fos.write(pdfBytes);
            //    fos.close();

            // 2. Enviar este pdfBytes por correo electrónico (próximo paso)
            //    emailService.sendPurchaseReceiptEmail(client.getEmail(), pdfBytes);


        } catch (IOException e) {
            // Manejar el error de generación de PDF
            // Loggear el error, quizás notificar al usuario que el PDF no pudo ser generado
            e.printStackTrace();
        }

        return "redirect:/cajero/sales-point?success=true";
    }
}
