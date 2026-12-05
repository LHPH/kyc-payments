package com.kyc.payments.services;

import com.kyc.core.exception.KycSoapException;
import com.kyc.core.model.MessageData;
import com.kyc.core.properties.KycMessages;
import com.kyc.core.security.SecureKycUser;
import com.kyc.payments.entity.KycCustomerPaymentMethod;
import com.kyc.payments.mappers.CustomerPaymentMethodMapper;
import com.kyc.payments.repositories.KycCustomerPaymentMethodRepository;
import com.kyc.payments.ws.paymenttypes.GetCustomerPaymentMethodResponse;
import com.kyc.payments.ws.paymenttypes.UpdateCustomerPaymentMethodRequest;
import com.kyc.payments.ws.paymenttypes.UpdateCustomerPaymentMethodResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;

import java.util.List;
import java.util.Optional;

import static com.kyc.payments.constants.AppConstants.ERROR_CODE_005;

@Slf4j
@Service
public class CustomerPaymentMethodService {

    @Autowired
    private KycCustomerPaymentMethodRepository repository;

    @Autowired
    private CustomerPaymentMethodMapper mapper;

    @Autowired
    private UserHandlingService userHandlingService;

    @Autowired
    private KycMessages kycMessages;

    public UpdateCustomerPaymentMethodResponse saveCustomerPaymentMethod(UpdateCustomerPaymentMethodRequest req){

       try{

           Authentication auth =  SecurityContextHolder.getContext().getAuthentication();
           SecureKycUser user = (SecureKycUser) auth.getDetails();

           Long id = user.getId();
           log.info("Saving payment method for user {}",id);
           Long idCustomer = userHandlingService.getIdCustomer(user);

           Optional<KycCustomerPaymentMethod> opMethod = Optional.ofNullable(req.getPaymentMethod().getId())
                   .flatMap(idCustomerPaymentMethod -> repository.findByIdAndIdCustomer(idCustomerPaymentMethod, idCustomer));

           KycCustomerPaymentMethod method;
           String resultOperation;
           if(opMethod.isPresent()){

               method = opMethod.get();
               log.info("Updating method with id {}",method.getId());
               mapper.toUpdateEntity(method,req.getPaymentMethod());
               resultOperation = "SUCCESS UPDATING CUSTOMER PAYMENT METHOD";
           }
           else{
               log.info("Creating new payment method for customer {}",id);
               method = mapper.toEntity(req.getPaymentMethod(),idCustomer);
               resultOperation = "SUCCESS SAVING CUSTOMER PAYMENT METHOD";
           }

           KycCustomerPaymentMethod result = repository.save(method);
           log.info("Saving/Updating was successful for method with id {}",result.getId());

           UpdateCustomerPaymentMethodResponse response = new UpdateCustomerPaymentMethodResponse();
           response.setMessage(resultOperation);

           return response;
       }
       catch(DataAccessException ex){

           MessageData messageData = kycMessages.getMessage(ERROR_CODE_005);
           throw KycSoapException.builderSoapException()
                   .faultCode(SoapFaultDefinition.SERVER)
                   .errorData(messageData)
                   .exception(ex)
                   .build();
       }
    }

    public GetCustomerPaymentMethodResponse getCustomerPaymentMethods(){

       try{

           Authentication auth =  SecurityContextHolder.getContext().getAuthentication();
           SecureKycUser user = (SecureKycUser) auth.getDetails();

           Long id = user.getId();
           log.info("Getting customer payment methods for user {}",id);
           Long idCustomer  = userHandlingService.getIdCustomer(user);

           List<KycCustomerPaymentMethod> result = repository.findAllCustomerPaymentMethod(idCustomer);

           GetCustomerPaymentMethodResponse response = new GetCustomerPaymentMethodResponse();

           response.getPaymentMethods()
                   .addAll(result.stream()
                           .map(mapper::toModel)
                           .toList());
           return response;
       }
       catch(DataAccessException ex){

           MessageData messageData = kycMessages.getMessage(ERROR_CODE_005);
           throw KycSoapException.builderSoapException()
                   .faultCode(SoapFaultDefinition.SERVER)
                   .errorData(messageData)
                   .exception(ex)
                   .build();
       }
    }

}
