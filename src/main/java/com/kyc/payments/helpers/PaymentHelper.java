package com.kyc.payments.helpers;

import com.kyc.core.exception.KycSoapException;
import com.kyc.core.model.MessageData;
import com.kyc.core.properties.KycMessages;
import com.kyc.payments.entity.KycCustomerBillControl;
import com.kyc.payments.ws.coretypes.PaymentData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;

import static com.kyc.payments.constants.AppConstants.ERROR_CODE_011;

@Slf4j
@Component
public class PaymentHelper {

    @Autowired
    private KycMessages kycMessages;

    public boolean isEnoughAmountToBePaid(PaymentData paymentData, KycCustomerBillControl billControl){

        double amountToBePaid = billControl.getTotalAmount();
        double amountToPay = paymentData.getAmount();

        return amountToBePaid <= amountToPay;
    }

    public void checkAmountToPay(PaymentData paymentData, KycCustomerBillControl billControl) throws KycSoapException {

        if(!isEnoughAmountToBePaid(paymentData, billControl)){
            MessageData messageData = kycMessages.getMessage(ERROR_CODE_011);
            throw KycSoapException.builderSoapException()
                    .faultCode(SoapFaultDefinition.CLIENT)
                    .errorData(messageData)
                    .inputData(paymentData)
                    .build();
        }
    }
}
