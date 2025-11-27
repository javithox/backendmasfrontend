package com.example.demo.config;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            if (product.getImagenUrl() == null || product.getImagenUrl().isEmpty()) {
                String category = product.getCategoria() != null ? product.getCategoria().toLowerCase() : "";
                String imageUrl = "/assets/gpu.png"; // Default

                if (category.contains("procesador") || category.contains("cpu")) {
                    imageUrl = "/assets/cpu.png";
                } else if (category.contains("teclado")) {
                    imageUrl = "/assets/keyboard.png";
                } else if (category.contains("mouse") || category.contains("raton")) {
                    imageUrl = "/assets/mouse.png"; // We'll map this to gpu.png if mouse.png doesn't exist yet, or user
                                                    // can add it later
                } else if (category.contains("monitor") || category.contains("pantalla")) {
                    imageUrl = "/assets/monitor.png";
                } else if (category.contains("audifono") || category.contains("headset")) {
                    imageUrl = "/assets/headset.png";
                }

                // Fallback for missing assets (since we hit rate limit)
                // We only have gpu, cpu, keyboard.
                if (imageUrl.equals("/assets/mouse.png") || imageUrl.equals("/assets/headset.png")
                        || imageUrl.equals("/assets/monitor.png")) {
                    // Use keyboard for peripherals, gpu for others for now
                    if (imageUrl.equals("/assets/mouse.png"))
                        imageUrl = "/assets/keyboard.png";
                    else
                        imageUrl = "/assets/gpu.png";
                }

                product.setImagenUrl(imageUrl);
                productRepository.save(product);
            }
        }
    }
}
