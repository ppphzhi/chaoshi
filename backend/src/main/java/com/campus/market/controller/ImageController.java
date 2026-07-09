package com.campus.market.controller;

import com.campus.market.model.ImageUploadResult;
import com.campus.market.model.RespBean;
import com.campus.market.service.ImageStorageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.net.URI;
import java.net.URL;

@RestController
@RequestMapping("/images")
public class ImageController extends BaseController {
    private final ImageStorageService imageStorageService;

    public ImageController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/upload")
    public RespBean<ImageUploadResult> upload(@RequestParam(value = "file", required = false) MultipartFile file,
                                              @RequestParam(defaultValue = "goods") String scene,
                                              @RequestParam(required = false) Long goodsId,
                                              @RequestParam(required = false) Long evaluateId) throws IOException {
        return RespBean.ok("涓婁紶鎴愬姛", imageStorageService.upload(file, currentUser(), scene, goodsId, evaluateId));
    }

    @GetMapping("/view")
    public ResponseEntity<Void> view(@RequestParam String objectName) throws IOException {
        URL signedUrl = imageStorageService.signedUrl(objectName);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(signedUrl.toString())).build();
    }

    @GetMapping("/sign")
    public RespBean<String> sign(@RequestParam String objectName) {
        URL signedUrl = imageStorageService.signedUrl(objectName);
        return RespBean.ok("鐢熸垚鎴愬姛", signedUrl.toString());
    }
}
