package org.delcom.ifs25050springbootsopanchat.adapter.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IDrafPesanRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryDrafPesanRepository implements IDrafPesanRepository {
    private final Map<Integer, DrafPesanWA> store = new LinkedHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(1);

    @Override
    public DrafPesanWA save(DrafPesanWA entity) {
        if (entity.getId() == null) {
            entity.setId(seq.getAndIncrement());
        }
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<DrafPesanWA> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<DrafPesanWA> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<DrafPesanWA> findByPengajuanIzinId(Integer pengajuanIzinId) {
        return store.values().stream()
                .filter(d -> pengajuanIzinId.equals(d.getPengajuanIzinId()))
                .toList();
    }

    @Override
    public List<DrafPesanWA> findByUserId(Integer userId) {
        return store.values().stream()
                .filter(d -> userId.equals(d.getUserId()))
                .toList();
    }

    @Override
    public void deleteById(Integer id) {
        store.remove(id);
    }

    @Override
    public void deleteByPengajuanIzinId(Integer pengajuanIzinId) {
        store.values().removeIf(d -> pengajuanIzinId.equals(d.getPengajuanIzinId()));
    }
}
