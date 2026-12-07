package org.delcom.ifs25050springbootsopanchat.domain.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import java.util.List;

public interface IPengajuanIzinRepository extends IRepository<PengajuanIzin, Integer> {
    List<PengajuanIzin> findByUserId(Integer userId);
}
