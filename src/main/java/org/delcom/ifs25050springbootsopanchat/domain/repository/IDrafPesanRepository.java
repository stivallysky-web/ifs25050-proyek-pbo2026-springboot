package org.delcom.ifs25050springbootsopanchat.domain.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import java.util.List;

public interface IDrafPesanRepository extends IRepository<DrafPesanWA, Integer> {
    List<DrafPesanWA> findByPengajuanIzinId(Integer pengajuanIzinId);
    List<DrafPesanWA> findByUserId(Integer userId);
    void deleteByPengajuanIzinId(Integer pengajuanIzinId);
}
