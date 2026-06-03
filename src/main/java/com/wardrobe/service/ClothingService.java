package com.wardrobe.service;

import com.wardrobe.entity.Clothing;
import com.wardrobe.repository.ClothingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ClothingService {

    private final ClothingRepository clothingRepository;
    private final Path uploadDir = Paths.get("./uploads");

    public ClothingService(ClothingRepository clothingRepository) {
        this.clothingRepository = clothingRepository;
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException ignored) {}
    }

    public List<Clothing> findAllActive() {
        return clothingRepository.findByStatusOrderByCreatedAtDesc(1);
    }

    public List<Clothing> findAll() {
        return clothingRepository.findAll();
    }

    public List<Clothing> findByCategory(String category) {
        return clothingRepository.findByCategoryAndStatus(category, 1);
    }

    public List<Clothing> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAllActive();
        }
        return clothingRepository.search(keyword);
    }

    public Clothing findById(Long id) {
        return clothingRepository.findById(id).orElse(null);
    }

    public List<String> getCategories() {
        return clothingRepository.findDistinctCategories();
    }

    @Transactional
    public Clothing save(Clothing clothing, MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Files.copy(image.getInputStream(), uploadDir.resolve(filename));
            clothing.setImageUrl("/uploads/" + filename);
        }
        return clothingRepository.save(clothing);
    }

    @Transactional
    public Clothing update(Long id, Clothing updated, MultipartFile image) throws IOException {
        Clothing existing = clothingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("服装不存在"));
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setCategory(updated.getCategory());
        existing.setSize(updated.getSize());
        existing.setColor(updated.getColor());
        existing.setStock(updated.getStock());
        if (image != null && !image.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Files.copy(image.getInputStream(), uploadDir.resolve(filename));
            existing.setImageUrl("/uploads/" + filename);
        }
        return clothingRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Clothing clothing = clothingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("服装不存在"));
        clothing.setStatus(0);
        clothingRepository.save(clothing);
    }
}
