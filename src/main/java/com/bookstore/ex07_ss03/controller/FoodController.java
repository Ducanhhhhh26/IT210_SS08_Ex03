package com.bookstore.ex07_ss03.controller;

import com.bookstore.ex07_ss03.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class FoodController {
    // static in-memory storage
    private static final List<Food> FOOD_STORE = new ArrayList<>();

    // categories for the select in the form
    private static final String[] CATEGORIES = {"Khai vị", "Món chính", "Đồ uống"};

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024; // 5MB

    @GetMapping("/foods/new")
    public String newFoodForm(Model model) {
        model.addAttribute("categories", CATEGORIES);
        return "food_form"; // ensure a view exists or user can adapt
    }

    @PostMapping("/foods")
    public String createFood(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("price") double price,
            @RequestParam("image") MultipartFile file,
            Model model
    ) {
        // Validation: file present
        if (file == null || file.isEmpty()) {
            model.addAttribute("error", "Vui lòng đính kèm ảnh.");
            return "food_form";
        }

        // Validate content type - only images
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            model.addAttribute("error", "Chỉ chấp nhận file ảnh (jpg, png, jpeg).");
            return "food_form";
        }

        // Validate extension
        String originalFilename = file.getOriginalFilename();
        String lower = originalFilename == null ? "" : originalFilename.toLowerCase();
        if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png"))) {
            model.addAttribute("error", "Định dạng file không hợp lệ. Chỉ jpg, jpeg, png.");
            return "food_form";
        }

        // Validate price
        if (price < 0) {
            model.addAttribute("error", "Giá phải lớn hơn hoặc bằng 0.");
            return "food_form";
        }

        // Validate file size (server-side friendly check)
        if (file.getSize() > MAX_FILE_BYTES) {
            model.addAttribute("error", "Kích thước ảnh phải <= 5MB.");
            return "food_form";
        }

        // Ensure upload dir exists
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                model.addAttribute("error", "Không thể tạo thư mục lưu file trên server.");
                return "food_form";
            }
        }

        // Save file - use a safe filename
        String safeName = System.currentTimeMillis() + "_" + (originalFilename == null ? "image" : originalFilename.replaceAll("\\s+", "_"));
        File serverFile = new File(UPLOAD_DIR, safeName);
        try {
            file.transferTo(serverFile);
        } catch (IOException e) {
            model.addAttribute("error", "Lỗi khi lưu file: " + e.getMessage());
            return "food_form";
        }

        // Create Food object and add to static list
        // imagePath should be the URL path so it can be accessed via /uploads/{filename}
        String imageUrlPath = "/uploads/" + safeName;
        Food food = new Food(name, category, price, imageUrlPath);
        synchronized (FOOD_STORE) {
            FOOD_STORE.add(food);
        }

        // Logging to console: the added item and total count
        System.out.println("Added food: " + food);
        System.out.println("Total foods: " + FOOD_STORE.size());

        model.addAttribute("success", "Thêm món thành công.");
        model.addAttribute("food", food);
        model.addAttribute("count", FOOD_STORE.size());
        return "food_success"; // user can create this view
    }

    // small helper to expose list (optional)
    @GetMapping("/foods")
    public String listFoods(Model model){
        model.addAttribute("foods", FOOD_STORE);
        return "food_list";
    }
}
