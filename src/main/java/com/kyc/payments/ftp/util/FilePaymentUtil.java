package com.kyc.payments.ftp.util;


import com.kyc.core.validation.model.RuleValidation;
import com.kyc.core.validation.rules.ExpectPatternRuleValidation;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_APP;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_APP_INDEX_LIMIT;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_DATE;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_DATE_INDEX_LIMIT;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_ID_BILL;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_ID_BILL_INDEX_LIMIT;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_VERIFIED_DIGITS;
import static com.kyc.payments.constants.AppConstants.FILE_REFERENCE_VERIFIED_DIGITS_INDEX_LIMIT;

public final class FilePaymentUtil {

    public static final String FILE_PAYMENT_NAME_PATTERN= "(PA_)[A-Z\\d]{3}\\_[\\d]{8}\\_[\\d]{1,2}(.txt)";

    public static final List<RuleValidation<String>> rulesReference;
    public static final List<RuleValidation<String>> rulesAmount;
    public static final List<RuleValidation<String>> rulesConcept;
    public static final List<RuleValidation<String>> rulesDate;

    static {
        rulesReference = List.of(new ExpectPatternRuleValidation("^(KYC)[\\d]{10}[\\d]{8}$",true,"Invalid format"));
        rulesAmount = List.of(new ExpectPatternRuleValidation("^[\\d]{1,10}(\\.[\\d]{2})?$",true,"Invalid format"));
        rulesConcept = List.of(new ExpectPatternRuleValidation("^[\\w\\s]{5,30}$",true,"Invalid format"));
        rulesDate = List.of(new ExpectPatternRuleValidation("^[\\d]{4}\\-[\\d]{2}\\-[\\d]{2}\\s[\\d]{2}\\:[\\d]{2}\\:[\\d]{2}$",true,"Invalid format"));
    }

    public static String getFieldFromReference(String reference, String field){

        if(StringUtils.length(reference)!=21){
            return null;
        }

       return switch (field){
            case FILE_REFERENCE_APP -> reference.substring(0,FILE_REFERENCE_APP_INDEX_LIMIT);
            case FILE_REFERENCE_ID_BILL -> reference.substring(FILE_REFERENCE_APP_INDEX_LIMIT,FILE_REFERENCE_ID_BILL_INDEX_LIMIT);
            case FILE_REFERENCE_DATE -> reference.substring(FILE_REFERENCE_ID_BILL_INDEX_LIMIT,FILE_REFERENCE_DATE_INDEX_LIMIT);
            case FILE_REFERENCE_VERIFIED_DIGITS ->  reference.substring(FILE_REFERENCE_DATE_INDEX_LIMIT,FILE_REFERENCE_VERIFIED_DIGITS_INDEX_LIMIT);
            default -> null;
        };
    }

    private FilePaymentUtil() {}
}
