package com.campus.lostfound.service;

import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.config.CacheNames;
import com.campus.lostfound.dto.AnnouncementDto;
import com.campus.lostfound.dto.AnnouncementRequest;
import com.campus.lostfound.entity.Announcement;
import com.campus.lostfound.repository.AnnouncementRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    @Cacheable(cacheNames = CacheNames.ANNOUNCEMENTS, key = "'active'")
    @Transactional(readOnly = true)
    public List<AnnouncementDto> activeList() {
        List<AnnouncementDto> result = new ArrayList<>();
        for (Announcement announcement : announcementRepository.findByActiveTrueOrderByCreatedAtDesc()) {
            result.add(AnnouncementDto.from(announcement));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> adminList() {
        List<AnnouncementDto> result = new ArrayList<>();
        for (Announcement announcement : announcementRepository.findAllByOrderByCreatedAtDesc()) {
            result.add(AnnouncementDto.from(announcement));
        }
        return result;
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.ANNOUNCEMENTS, allEntries = true)
    public AnnouncementDto create(AnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content().trim());
        announcement.setActive(request.active() == null || request.active());
        announcementRepository.save(announcement);
        return AnnouncementDto.from(announcement);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.ANNOUNCEMENTS, allEntries = true)
    public AnnouncementDto update(Long id, AnnouncementRequest request) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("公告不存在"));
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content().trim());
        if (request.active() != null) {
            announcement.setActive(request.active());
        }
        announcementRepository.save(announcement);
        return AnnouncementDto.from(announcement);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.ANNOUNCEMENTS, allEntries = true)
    public void delete(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("公告不存在"));
        announcementRepository.delete(announcement);
    }
}
