package org.delcom.ifs25050springbootsopanchat.adapter.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IPengajuanIzinRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryPengajuanIzinRepository implements IPengajuanIzinRepository {
    private final Map<Integer, PengajuanIzin> store = new LinkedHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(1);

    @Override
    public PengajuanIzin save(PengajuanIzin entity) {
        if (entity.getId() == null) {
            entity.setId(seq.getAndIncrement());
        }
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<PengajuanIzin> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<PengajuanIzin> findByUserId(Integer userId) {
        return store.values().stream()
                .filter(i -> userId.equals(i.getUserId()))
                .toList();
    }

    @Override
    public List<PengajuanIzin> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(Integer id) {
        store.remove(id);
    }
}
