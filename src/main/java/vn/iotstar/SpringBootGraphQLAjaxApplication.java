package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import vn.iotstar.entity.Category;  
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@SpringBootApplication
public class SpringBootGraphQLAjaxApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringBootGraphQLAjaxApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(CategoryRepository catRepo, ProductRepository prodRepo) {
        return args -> {
            if (catRepo.count() == 0) {
                Category c1 = saveCat(catRepo, "Phụ kiện");
                Category c2 = saveCat(catRepo, "Điện thoại");
                Category c3 = saveCat(catRepo, "Laptop");

                saveProd(prodRepo, "Chuột không dây", 450000.0, 50, "DPI 4000", c1);
                saveProd(prodRepo, "Bàn phím cơ 65%", 1850000.0, 30, "Hot-swap RGB", c1);
                saveProd(prodRepo, "Redmi Note 14", 5900000.0, 40, "AMOLED 120Hz", c2);
                saveProd(prodRepo, "Galaxy S25 Ultra", 31900000.0, 15, "Snapdragon Flagship", c2);
                saveProd(prodRepo, "ThinkPad E14", 19500000.0, 10, "Core Ultra 5", c3);
                saveProd(prodRepo, "MacBook Pro 14", 42000000.0, 8, "M4 Pro chip", c3);
            }
        };
    }

    private Category saveCat(CategoryRepository repo, String name) {
        Category c = new Category();
        c.setName(name);
        c.setImages("default.png");
        return repo.save(c);
    }

    private void saveProd(ProductRepository repo, String title, Double price, int qty, String desc, Category cat) {
        Product p = new Product();
        p.setTitle(title);
        p.setPrice(price);
        p.setQuantity(qty);
        p.setDescription(desc);
        p.setCategory(cat);
        repo.save(p);
    }
}