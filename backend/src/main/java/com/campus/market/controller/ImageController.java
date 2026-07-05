package com.campus.market.controller;

import com.campus.market.model.ImageUploadResult;
import com.campus.market.model.RespBean;
import com.campus.market.service.ImageStorageService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URL;

@RestController
@RequestMapping("/images")
public class ImageController extends BaseController {
    private final ImageStorageService imageStorageService;

    public ImageController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/upload")
    public RespBean<ImageUploadResult> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(defaultValue = "goods") String scene,
                                              @RequestParam(required = false) Long goodsId,
                                              @RequestParam(required = false) Long evaluateId) throws IOException {
        return RespBean.ok("上传成功", imageStorageService.upload(file, currentUser(), scene, goodsId, evaluateId));
    }

    @GetMapping("/view")
    public Object view(@RequestParam String objectName, HttpServletResponse response) throws IOException {
        URL signedUrl = imageStorageService.signedUrl(objectName);
        if (signedUrl != null) {
            response.sendRedirect(signedUrl.toString());
            return null;
        }
        File file = imageStorageService.localFile(objectName);
        return ResponseEntity.ok(new FileSystemResource(file));
    }

    @GetMapping("/sign")
    public RespBean<String> sign(@RequestParam String objectName) {
        URL signedUrl = imageStorageService.signedUrl(objectName);
        if (signedUrl != null) {
            return RespBean.ok("生成成功", signedUrl.toString());
        }
        return RespBean.ok("生成成功", "/uploads/" + objectName);
    }
}
