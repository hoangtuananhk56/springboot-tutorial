package com.example.apidemo.Springboot.tutorial.Controllers;

import com.example.apidemo.Springboot.tutorial.Models.Product;
import com.example.apidemo.Springboot.tutorial.Models.ResponseObject;
import com.example.apidemo.Springboot.tutorial.Services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/products")
public class ProductController {
    // DI = Dependency Injection
    @Autowired
    private ProductService productService;

    @GetMapping("")
    ResponseEntity<ResponseObject> getProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.status(HttpStatus.OK).body(
                new ResponseObject("ok", "Query all products successfully", products));
    }

    @GetMapping("/{id}")
    ResponseEntity<ResponseObject> getProduct(@PathVariable Long id) {
        Optional<Product> product = productService.getProductById(id);

        return product.isPresent() ? ResponseEntity.status(HttpStatus.OK).body(
                new ResponseObject("ok", "Query product successfully", product))
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new ResponseObject("error", "Cannot found product by id " + id, ""));
    }

    @PostMapping("/insert")
    ResponseEntity<ResponseObject> insertProduct(@RequestBody Product body) {
        List<Product> products = productService.findByProductName(body.getProductName());
        if (products.size() > 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ResponseObject("error", "Product name already taken", ""));
        }
        Product savedProduct = productService.saveProduct(body);
        return ResponseEntity.status(HttpStatus.OK).body(
                new ResponseObject("ok", "insert product successfully", savedProduct));
    }

    @PutMapping("/{id}")
    ResponseEntity<ResponseObject> upsertProduct(@RequestBody Product body, @PathVariable Long id) {
        try {
            Product updatedProduct = productService.updateProduct(id, body);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseObject("ok", "update product successfully", updatedProduct));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ResponseObject("error", e.getMessage(), ""));
        }
    }

    @DeleteMapping("/{id}")
    ResponseEntity<ResponseObject> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.status(HttpStatus.OK).body(
                    new ResponseObject("ok", "delete product successfully by id " + id, ""));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ResponseObject("error", e.getMessage(), ""));
        }
    }
}
