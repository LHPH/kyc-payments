package com.kyc.payments.repositories;

import com.kyc.payments.entity.KycFilePaymentLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycFilePaymentLogRepository extends JpaRepository<KycFilePaymentLog, Long> {
}
