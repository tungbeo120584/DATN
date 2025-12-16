package com.example.datn_v2.service;

import com.example.datn_v2.dto.ThuocRequest;
import com.example.datn_v2.entity.Thuoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ThuocService {

    Page<Thuoc> search(String q, Pageable pageable);

    Thuoc create(ThuocRequest req);

    Thuoc update(Integer id, ThuocRequest req);

    Optional<Thuoc> findById(Integer id);

    void delete(Integer id);
}
