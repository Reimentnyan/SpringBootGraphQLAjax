package vn.iotstar.controller;

import org.springframework.data.domain.*;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.util.List;

@Controller
public class ShopGraphQLController {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ShopGraphQLController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public record CategoryInput(String name, String images) {}
    public record ProductInput(String title, Integer quantity, String description, Double price, Long categoryId) {}
    public record CategoryPage(List<Category> content, int totalPages, long totalElements, int pageNumber, int pageSize) {}
    public record ProductPage(List<Product> content, int totalPages, long totalElements, int pageNumber, int pageSize) {}


    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryIdOrderByPriceAsc(categoryId);
    }

    @QueryMapping
    public List<Category> allCategories() {
        return categoryRepository.findAll(Sort.by("id").ascending());
    }

    @QueryMapping
    public CategoryPage searchCategories(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        Pageable pageable = PageRequest.of(page == null ? 0 : page, size == null ? 5 : size, Sort.by("id").descending());
        Page<Category> result = (keyword == null || keyword.isBlank())
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        return new CategoryPage(result.getContent(), result.getTotalPages(), result.getTotalElements(), result.getNumber(), result.getSize());
    }

    @QueryMapping
    public ProductPage searchProducts(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        Pageable pageable = PageRequest.of(page == null ? 0 : page, size == null ? 5 : size, Sort.by("id").descending());
        Page<Product> result = (keyword == null || keyword.isBlank())
                ? productRepository.findAll(pageable)
                : productRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable);
        return new ProductPage(result.getContent(), result.getTotalPages(), result.getTotalElements(), result.getNumber(), result.getSize());
    }


    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category c = new Category();
        c.setName(input.name());
        c.setImages(input.images());
        return categoryRepository.save(c);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        c.setName(input.name());
        c.setImages(input.images());
        return categoryRepository.save(c);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        categoryRepository.deleteById(id);
        return true;
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category c = categoryRepository.findById(input.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Product p = new Product();
        p.setTitle(input.title());
        p.setQuantity(input.quantity());
        p.setDescription(input.description());
        p.setPrice(input.price());
        p.setCategory(c);
        return productRepository.save(p);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product p = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        Category c = categoryRepository.findById(input.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        p.setTitle(input.title());
        p.setQuantity(input.quantity());
        p.setDescription(input.description());
        p.setPrice(input.price());
        p.setCategory(c);