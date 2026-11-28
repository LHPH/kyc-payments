package com.kyc.payments.ftp.util;


import com.kyc.core.validation.model.RuleValidation;
import com.kyc.core.validation.rules.ExpectPatternRuleValidation;

import java.util.List;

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

    private FilePaymentUtil() {}
}
