package com.campus.market.controller;

import com.campus.market.model.PageResult;
import com.campus.market.model.Product;
import com.campus.market.model.RespBean;
import com.campus.market.model.ImageUploadResult;
import com.campus.market.service.ImageStorageService;
import com.campus.market.service.ProductService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController extends BaseController {
    private final ProductService productService;
    private final ImageStorageService imageStorageService;

    public ProductController(ProductService productService, ImageStorageService imageStorageService) {
        this.productService = productService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public RespBean<PageResult<Product>> page(String keyword, Long categoryId, String status, String auditStatus, String quality, BigDecimal minPrice, BigDecimal maxPrice, String sort, Integer page, Integer size) {
        return RespBean.ok("鏌ヨ鎴愬姛", productService.page(keyword, categoryId, status, auditStatus, quality, minPrice, maxPrice, sort, page, size));
    }

    @GetMapping("/{id}")
    public RespBean<Product> detail(@PathVariable Long id) {
        return RespBean.ok("鏌ヨ鎴愬姛", productService.get(id));
    }

    @GetMapping("/mine")
    public RespBean<List<Product>> mine() {
        return RespBean.ok("鏌ヨ鎴愬姛", productService.mine(currentUser().getId()));
    }

    @PostMapping
    public RespBean<Product> create(@RequestBody Product product) {
        return RespBean.ok("鍙戝竷鎴愬姛锛岀瓑寰呯鐞嗗憳瀹℃牳", productService.create(product, currentUser()));
    }

    @PutMapping("/{id}")
    public RespBean<Void> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.update(product, currentUser());
        return RespBean.ok("淇敼鎴愬姛锛岀瓑寰呯鐞嗗憳閲嶆柊瀹℃牳");
    }

    @PutMapping("/{id}/status")
    public RespBean<Void> changeStatus(@PathVariable Long id, @RequestParam String status) {
        productService.changeOwnerStatus(id, currentUser().getId(), status);
        return RespBean.ok("鎿嶄綔鎴愬姛");
    }

    @DeleteMapping("/{id}")
    public RespBean<Void> delete(@PathVariable Long id) {
        productService.delete(id, currentUser().getId());
        return RespBean.ok("鍒犻櫎鎴愬姛");
    }

    @PostMapping("/upload")
    public RespBean<ImageUploadResult> upload(@RequestParam(value = "file", required = false) MultipartFile file, @RequestParam(required = false) Long goodsId) throws IOException {
        return RespBean.ok("涓婁紶鎴愬姛", imageStorageService.upload(file, currentUser(), "goods", goodsId, null));
    }
}
