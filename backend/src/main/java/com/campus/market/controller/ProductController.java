package com.campus.market.controller;

import com.campus.market.model.PageResult;
import com.campus.market.model.Product;
import com.campus.market.model.RespBean;
import com.campus.market.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController extends BaseController {
    private final ProductService productService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public RespBean<PageResult<Product>> page(String keyword, Long categoryId, String status, Integer page, Integer size) {
        return RespBean.ok("查询成功", productService.page(keyword, categoryId, status, page, size));
    }

    @GetMapping("/{id}")
    public RespBean<Product> detail(@PathVariable Long id) {
        return RespBean.ok("查询成功", productService.get(id));
    }

    @GetMapping("/mine")
    public RespBean<List<Product>> mine() {
        return RespBean.ok("查询成功", productService.mine(currentUser().getId()));
    }

    @PostMapping
    public RespBean<Product> create(@RequestBody Product product) {
        return RespBean.ok("发布成功", productService.create(product, currentUser().getId()));
    }

    @PutMapping("/{id}")
    public RespBean<Void> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.update(product, currentUser().getId());
        return RespBean.ok("修改成功");
    }

    @PutMapping("/{id}/status")
    public RespBean<Void> changeStatus(@PathVariable Long id, @RequestParam String status) {
        productService.changeOwnerStatus(id, currentUser().getId(), status);
        return RespBean.ok("操作成功");
    }

    @PostMapping("/upload")
    public RespBean<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String suffix = original.contains(".") ? original.substring(original.lastIndexOf(".")) : "";
        String name = UUID.randomUUID().toString().replace("-", "") + suffix;
        file.transferTo(new File(dir, name));
        return RespBean.ok("上传成功", "/uploads/" + name);
    }
}
