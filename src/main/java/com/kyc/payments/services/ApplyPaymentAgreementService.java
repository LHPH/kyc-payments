package com.kyc.payments.services;

import com.kyc.core.exception.KycException;
import com.kyc.core.exception.KycSoapException;
import com.kyc.core.model.MessageData;
import com.kyc.core.properties.KycMessages;
import com.kyc.payments.entity.KycCustomerBillControl;
import com.kyc.payments.entity.KycPayment;
import com.kyc.payments.enums.PaymentStatusEnum;
import com.kyc.payments.enums.TransactionStatusEnum;
import com.kyc.payments.ftp.model.FilePaymentData;
import com.kyc.payments.mappers.PaymentMapper;
import com.kyc.payments.ws.coretypes.PaymentData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.kyc.payments.constants.AppConstants.ERROR_CODE_010;

@Slf4j
@Service
public class ApplyPaymentAgreementService {

    @Autowired
    private PaymentMapper paymentMapper;
    @Autowired
    private RecordPaymentService recordPaymentService;
    @Autowired
    private BillService billService;
    @Autowired
    private UserHandlingService userHandlingService;
    @Autowired
    private KycMessages kycMessages;


    public void executePaymentAgreement(FilePaymentData filePaymentData){

        Long id = userHandlingService.getIdSystem();
        PaymentData paymentData = paymentMapper.toPaymentData(filePaymentData);

        KycCustomerBillControl billControl = billService.getCustomerBill(paymentData);

        try{

            Double amount = filePaymentData.getAmount();
            Double amountToPay = billControl.getTotalAmount();
            Long idCustomer = billControl.getIdCustomer();
            PaymentStatusEnum paymentStatusEnum;
            LocalDateTime datePayment = filePaymentData.getDate();
            TransactionStatusEnum transactionStatusEnum;

            if(amount<amountToPay){
                paymentStatusEnum = PaymentStatusEnum.REJECTED;
                transactionStatusEnum = TransactionStatusEnum.DECLINED;
            }
            else{
                paymentStatusEnum = PaymentStatusEnum.PAID;
                transactionStatusEnum = TransactionStatusEnum.APPROVED;
            }

            KycPayment kycPayment = paymentMapper.agreementPayment(paymentData,id,idCustomer,paymentStatusEnum.getId(),datePayment);
            KycPayment kycPaymentResult =  recordPaymentService.savePayment(kycPayment, transactionStatusEnum);

            if(PaymentStatusEnum.PAID.equals(paymentStatusEnum)){
                billService.payBill(billControl);
            }

            recordPaymentService.savePayment(kycPaymentResult,TransactionStatusEnum.SUCCESS);
        }
        catch(Exception ex){

            MessageData messageData = kycMessages.getMessage(ERROR_CODE_010);
            throw KycException.builder()
                    .errorData(messageData)
                    .inputData(filePaymentData)
                    .exception(ex)
                    .build();
        }
    }
}
